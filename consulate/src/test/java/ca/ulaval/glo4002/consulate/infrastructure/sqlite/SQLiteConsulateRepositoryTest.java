package ca.ulaval.glo4002.consulate.infrastructure.sqlite;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import ca.ulaval.glo4002.consulate.application.ConsulateService;
import ca.ulaval.glo4002.consulate.domain.ArrivalFact;
import ca.ulaval.glo4002.consulate.domain.Consulate;
import ca.ulaval.glo4002.consulate.domain.ConsulateStatus;
import ca.ulaval.glo4002.consulate.domain.DepartureFact;
import ca.ulaval.glo4002.consulate.domain.Fact;
import ca.ulaval.glo4002.consulate.domain.Facts;
import ca.ulaval.glo4002.consulate.domain.NightLog;
import ca.ulaval.glo4002.consulate.domain.Species;
import ca.ulaval.glo4002.consulate.domain.dimensions.HomeDimension;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.EntryRules;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.Lane;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneEntryType;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.Lanes;
import ca.ulaval.glo4002.consulate.domain.files.FileNotFoundException;
import ca.ulaval.glo4002.consulate.domain.files.FileStatus;
import ca.ulaval.glo4002.consulate.domain.files.PassageFile;
import ca.ulaval.glo4002.consulate.domain.hearing.NoHearingHeldException;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SQLiteConsulateRepositoryTest {

    private static final String DATABASE_FILE_NAME = "consulate.db";
    private static final ConsulateStatus INITIAL_STATUS = new ConsulateStatus(0, 0, 0);
    private static final int FIRST_NIGHT = 1;
    private static final int SECOND_NIGHT = 2;
    private static final int THIRD_NIGHT = 3;
    private static final int A_MASS_KG = 75;
    private static final String HEAVY_CURRENT_TRAVELLER = "EX-C1";
    private static final String WAITING_CURRENT_TRAVELLER = "EX-C2";
    private static final String STAYING_TRAVELLER = "EX-S1";
    private static final String RETURNING_TRAVELLER = "EX-P1";
    private static final String UNKNOWN_TRAVELLER = "EX-UNKNOWN";

    @TempDir
    private Path temporaryDirectory;

    @Test
    void givenNonexistentDatabase_whenRepositoryIsCreated_thenDatabaseFileIsCreated() {
        assertFalse(Files.exists(databasePath()));

        new SQLiteConsulateRepository(databasePath());

        assertTrue(Files.exists(databasePath()));
    }

    @Test
    void givenEmptyDatabase_whenGettingConsulate_thenReturnsNewConsulate() {
        Consulate consulate = new SQLiteConsulateRepository(databasePath()).getConsulate();

        assertEquals(INITIAL_STATUS, consulate.getStatus());
        assertTrue(consulate.findLastHearingReport().isEmpty());
        assertEquals(describe(new Consulate()), describe(consulate));
    }

    @Test
    void givenSavedConsulate_whenRestarting_thenWholeStateIsIdentical() {
        Consulate consulate = createConsulateWithHistory();
        new SQLiteConsulateRepository(databasePath()).save(consulate);

        Consulate restoredConsulate = new SQLiteConsulateRepository(databasePath()).getConsulate();

        assertEquals(describe(consulate), describe(restoredConsulate));
        assertEquals(consulate.getLastHearingReport(), restoredConsulate.getLastHearingReport());
    }

    @Test
    void givenSavedConsulate_whenRestarting_thenAmountsNullsAndOrderAreExact() {
        new SQLiteConsulateRepository(databasePath()).save(createConsulateWithHistory());

        Consulate restoredConsulate = new SQLiteConsulateRepository(databasePath()).getConsulate();

        PassageFile heavyFile = restoredConsulate.getCurrentPassageFile(HEAVY_CURRENT_TRAVELLER);
        PassageFile waitingFile = restoredConsulate.getCurrentPassageFile(WAITING_CURRENT_TRAVELLER);
        Lanes pendingSalaria = restoredConsulate.getPendingRules().get(HomeDimension.SALARIA);
        Lane closedConvoy = restoredConsulate.getEffectiveRules()
                .get(HomeDimension.BOUCANIA)
                .get(LaneEntryType.CONVOY);
        assertAll(
                () -> assertEquals(new BigDecimal("667.20"), heavyFile.getFeePaid()),
                () -> assertNull(waitingFile.getFeePaid()),
                () -> assertNull(waitingFile.getBoardedAtHearing()),
                () -> assertEquals(FileStatus.TO_BOARD, waitingFile.getStatus()),
                () -> assertEquals(List.of(FIRST_NIGHT, SECOND_NIGHT), nights(restoredConsulate)),
                () -> assertEquals(List.of(FIRST_NIGHT), restoredConsulate.getLastHearingReport().nightsRead()),
                () -> assertNull(closedConvoy.getDepartureThreshold()),
                () -> assertNull(closedConvoy.getEntryRules().getCrossingFee()),
                () -> assertFalse(pendingSalaria.containsKey(LaneEntryType.CONVOY)),
                () -> assertEquals(new BigDecimal("90.00"),
                        pendingSalaria.get(LaneEntryType.PORTAL).getEntryRules().getCrossingFee()));
    }

    @Test
    void givenRestartedConsulate_whenHoldingNextHearing_thenResultIsSameAsWithoutRestart() {
        Consulate consulateWithoutRestart = createConsulateWithHistory();
        new SQLiteConsulateRepository(databasePath()).save(createConsulateWithHistory());
        Consulate restoredConsulate = new SQLiteConsulateRepository(databasePath()).getConsulate();

        consulateWithoutRestart.executeHearing();
        restoredConsulate.executeHearing();

        assertEquals(describe(consulateWithoutRestart), describe(restoredConsulate));
        assertEquals(consulateWithoutRestart.getLastHearingReport(), restoredConsulate.getLastHearingReport());
        assertEquals(new BigDecimal("30.00"),
                restoredConsulate.getCurrentPassageFile(RETURNING_TRAVELLER).getFeePaid());
    }

    @Test
    void givenRepository_whenGettingConsulateTwice_thenEachOperationWorksOnItsOwnInstance() {
        SQLiteConsulateRepository repository = new SQLiteConsulateRepository(databasePath());
        Consulate firstInstance = repository.getConsulate();
        firstInstance.addNightLog(new NightLog(FIRST_NIGHT, new Facts()));

        Consulate secondInstance = repository.getConsulate();

        assertNotSame(firstInstance, secondInstance);
        assertEquals(INITIAL_STATUS, secondInstance.getStatus());
    }

    @Test
    void givenSavedConsulate_whenSaveFails_thenPreviousStateIsKeptInDatabase() {
        SQLiteConsulateRepository repository = new SQLiteConsulateRepository(databasePath());
        repository.save(createConsulateWithHistory());
        List<String> savedState = describe(repository.getConsulate());
        Consulate unsavableConsulate = repository.getConsulate();
        Facts facts = new Facts();
        facts.addFact(new ArrivalFact(null, HomeDimension.SALARIA, A_MASS_KG, Species.QUIDAM));
        unsavableConsulate.addNightLog(new NightLog(THIRD_NIGHT, facts));
        unsavableConsulate.executeHearing();

        assertThrows(IllegalStateException.class, () -> repository.save(unsavableConsulate));

        assertEquals(savedState, describe(repository.getConsulate()));
        assertEquals(savedState, describe(new SQLiteConsulateRepository(databasePath()).getConsulate()));
    }

    @Test
    void givenFailingHearing_whenReadingAgainAndRestarting_thenNoPartialChangeIsVisible() {
        SQLiteConsulateRepository repository = new SQLiteConsulateRepository(databasePath());
        ConsulateService service = new ConsulateService(repository);
        service.submitRules(HomeDimension.SALARIA, lanes(portal(2, "100.00")));
        Facts facts = new Facts();
        facts.addFact(new ArrivalFact(STAYING_TRAVELLER, HomeDimension.SALARIA, A_MASS_KG, Species.QUIDAM));
        facts.addFact(new DepartureFact(UNKNOWN_TRAVELLER));
        service.addNightLog(new NightLog(FIRST_NIGHT, facts));
        List<String> stateBeforeHearing = describe(repository.getConsulate());

        assertThrows(FileNotFoundException.class, service::executeHearing);

        ConsulateService restartedService = new ConsulateService(new SQLiteConsulateRepository(databasePath()));
        assertAll(
                () -> assertEquals(stateBeforeHearing, describe(repository.getConsulate())),
                () -> assertEquals(new ConsulateStatus(0, FIRST_NIGHT, 0), service.getStatus()),
                () -> assertThrows(NoHearingHeldException.class, service::getLastHearingReport),
                () -> assertThrows(FileNotFoundException.class,
                        () -> service.getCurrentPassageFile(STAYING_TRAVELLER)),
                () -> assertTrue(service.getEffectiveRules()
                        .get(HomeDimension.SALARIA)
                        .values()
                        .stream()
                        .noneMatch(Lane::isOpen)),
                () -> assertEquals(stateBeforeHearing, describe(new SQLiteConsulateRepository(databasePath())
                        .getConsulate())),
                () -> assertEquals(new ConsulateStatus(0, FIRST_NIGHT, 0), restartedService.getStatus()));
    }

    private Consulate createConsulateWithHistory() {
        Consulate consulate = new Consulate();
        consulate.submitRules(HomeDimension.SALARIA,
                lanes(portal(2, "100.00"), current(200, "1000.00"), convoy(4, "100.00")));
        Facts firstNightFacts = new Facts();
        admitAndLeave(firstNightFacts, "EX-P1", HomeDimension.SALARIA, A_MASS_KG, Species.QUIDAM);
        admitAndLeave(firstNightFacts, "EX-P2", HomeDimension.SALARIA, A_MASS_KG, Species.QUIDAM);
        admitAndLeave(firstNightFacts, "EX-P3", HomeDimension.SALARIA, A_MASS_KG, Species.QUIDAM);
        admitAndLeave(firstNightFacts, HEAVY_CURRENT_TRAVELLER, HomeDimension.SALARIA, 120, Species.ONDIN);
        admitAndLeave(firstNightFacts, WAITING_CURRENT_TRAVELLER, HomeDimension.SALARIA, 90, Species.ONDIN);
        admitAndLeave(firstNightFacts, "EX-C3", HomeDimension.SALARIA, 60, Species.ONDIN);
        admitAndLeave(firstNightFacts, "EX-M1", HomeDimension.SALARIA, A_MASS_KG, Species.MENHIR);
        firstNightFacts.addFact(new ArrivalFact(STAYING_TRAVELLER, HomeDimension.INVALID, A_MASS_KG, Species.INVALID));
        firstNightFacts.addFact(null);
        consulate.addNightLog(new NightLog(FIRST_NIGHT, firstNightFacts));
        consulate.executeHearing();

        Facts secondNightFacts = new Facts();
        admitAndLeave(secondNightFacts, RETURNING_TRAVELLER, HomeDimension.BOUCANIA, 80, Species.QUIDAM);
        consulate.addNightLog(new NightLog(SECOND_NIGHT, secondNightFacts));
        consulate.submitRules(HomeDimension.BOUCANIA, lanes(portal(5, "30.00")));
        consulate.submitRules(HomeDimension.SALARIA, lanes(portal(3, "90.00")));
        return consulate;
    }

    private void admitAndLeave(Facts facts, String existenceNumber, HomeDimension dimension, int massKg,
            Species species) {
        facts.addFact(new ArrivalFact(existenceNumber, dimension, massKg, species));
        facts.addFact(new DepartureFact(existenceNumber));
    }

    private Lanes lanes(Lane... servedLanes) {
        return new Lanes(List.of(servedLanes));
    }

    private Lane portal(int quota, String fee) {
        return new Lane(LaneEntryType.PORTAL, new EntryRules(quota, new BigDecimal(fee)));
    }

    private Lane current(int quota, String fee) {
        return new Lane(LaneEntryType.CURRENT, new EntryRules(quota, new BigDecimal(fee)));
    }

    private Lane convoy(int quota, String fee) {
        return new Lane(LaneEntryType.CONVOY, new EntryRules(quota, new BigDecimal(fee)));
    }

    private List<Integer> nights(Consulate consulate) {
        return consulate.getNightLogs().stream().map(NightLog::getNight).toList();
    }

    /**
     * Describes the whole aggregate. Ordered collections keep their order,
     * unordered ones (files, lanes) are sorted and ignored facts are skipped.
     */
    private List<String> describe(Consulate consulate) {
        List<String> description = new ArrayList<>();
        description.add("status " + consulate.getStatus());
        consulate.getNightLogs()
                .forEach(nightLog -> description.add("night " + nightLog.getNight() + " "
                        + nightLog.getFacts().stream().filter(Objects::nonNull).map(this::describe).toList()));
        description.addAll(consulate.getPassageFiles().stream().map(this::describe).sorted().toList());
        description.addAll(describe("effective", consulate.getEffectiveRules()));
        description.addAll(describe("pending", consulate.getPendingRules()));
        description.add("last hearing " + consulate.findLastHearingReport().map(Object::toString).orElse("none"));
        return description;
    }

    private String describe(Fact fact) {
        if (fact instanceof ArrivalFact arrival) {
            return "admitted " + arrival.getExistenceNumber() + " " + arrival.getHomeDimension() + " "
                    + arrival.getMassKg() + " " + arrival.getSpecies();
        }
        if (fact instanceof DepartureFact departure) {
            return "left " + departure.getExistenceNumber();
        }
        return "ignored fact";
    }

    private String describe(PassageFile file) {
        return "file " + file.getExistenceNumber() + " " + file.getVisit() + " " + file.getDimension() + " "
                + file.getMassKg() + " " + file.getSpecies() + " " + file.getOpenedAtHearing() + " "
                + file.getStatus() + " " + file.getBoardedAtHearing() + " " + file.getFeePaid();
    }

    private List<String> describe(String kind, Map<HomeDimension, Lanes> rules) {
        return rules.entrySet()
                .stream()
                .flatMap(entry -> entry.getValue()
                        .values()
                        .stream()
                        .map(lane -> kind + " " + entry.getKey() + " " + lane.getLaneEntryType() + " "
                                + lane.getLaneStatus() + " " + lane.getEntryRules().getEntryQuota() + " "
                                + lane.getEntryRules().getCrossingFee() + " " + lane.getWaitingTravellers() + " "
                                + lane.getDepartureThreshold()))
                .sorted()
                .toList();
    }

    private Path databasePath() {
        return temporaryDirectory.resolve(DATABASE_FILE_NAME);
    }
}
