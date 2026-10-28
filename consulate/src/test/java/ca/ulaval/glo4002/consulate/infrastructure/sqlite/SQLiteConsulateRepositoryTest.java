package ca.ulaval.glo4002.consulate.infrastructure.sqlite;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import ca.ulaval.glo4002.consulate.application.ConsulateService;
import ca.ulaval.glo4002.consulate.domain.Consulate;
import ca.ulaval.glo4002.consulate.domain.ConsulateStatus;
import ca.ulaval.glo4002.consulate.domain.Facts;
import ca.ulaval.glo4002.consulate.domain.NightLog;
import ca.ulaval.glo4002.consulate.domain.NightOutOfOrderException;
import ca.ulaval.glo4002.consulate.domain.dimensions.HomeDimension;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.Lane;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneEntryType;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.Lanes;
import ca.ulaval.glo4002.consulate.domain.files.FileStatus;
import ca.ulaval.glo4002.consulate.domain.files.PassageFile;

import static ca.ulaval.glo4002.consulate.infrastructure.sqlite.ConsulateTestFixtures.HEAVY_CURRENT_TRAVELLER;
import static ca.ulaval.glo4002.consulate.infrastructure.sqlite.ConsulateTestFixtures.RETURNING_TRAVELLER;
import static ca.ulaval.glo4002.consulate.infrastructure.sqlite.ConsulateTestFixtures.WAITING_CURRENT_TRAVELLER;
import static ca.ulaval.glo4002.consulate.infrastructure.sqlite.ConsulateTestFixtures.createConsulateWithHistory;
import static ca.ulaval.glo4002.consulate.infrastructure.sqlite.ConsulateTestFixtures.createConsulateWithOpenLanes;
import static ca.ulaval.glo4002.consulate.infrastructure.sqlite.ConsulateTestFixtures.describe;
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
    void givenTravellerWithTwoVisits_whenRestarting_thenBothVisitsAreRestored() {
        Consulate consulate = createConsulateWithHistory();
        consulate.executeHearing();
        new SQLiteConsulateRepository(databasePath()).save(consulate);

        Consulate restoredConsulate = new SQLiteConsulateRepository(databasePath()).getConsulate();

        PassageFile firstVisit = restoredConsulate.getVisitPassageFile(RETURNING_TRAVELLER, 1);
        PassageFile secondVisit = restoredConsulate.getVisitPassageFile(RETURNING_TRAVELLER, 2);
        assertAll(
                () -> assertEquals(describe(consulate.getVisitPassageFile(RETURNING_TRAVELLER, 1)),
                        describe(firstVisit)),
                () -> assertEquals(describe(consulate.getVisitPassageFile(RETURNING_TRAVELLER, 2)),
                        describe(secondVisit)),
                () -> assertEquals(HomeDimension.SALARIA, firstVisit.getDimension()),
                () -> assertEquals(HomeDimension.BOUCANIA, secondVisit.getDimension()),
                () -> assertEquals(describe(secondVisit),
                        describe(restoredConsulate.getCurrentPassageFile(RETURNING_TRAVELLER))));
    }

    @Test
    void givenReceivedNights_whenRestartingAndAddingAlreadyReceivedNight_thenItIsRejectedAndNothingIsSaved() {
        new SQLiteConsulateRepository(databasePath()).save(createConsulateWithOpenLanes());
        SQLiteConsulateRepository repository = new SQLiteConsulateRepository(databasePath());
        List<String> stateBeforeRejection = describe(repository.getConsulate());
        ConsulateService service = new ConsulateService(repository);

        assertAll(
                () -> assertThrows(NightOutOfOrderException.class,
                        () -> service.addNightLog(new NightLog(SECOND_NIGHT, new Facts()))),
                () -> assertThrows(NightOutOfOrderException.class,
                        () -> service.addNightLog(new NightLog(FIRST_NIGHT, new Facts()))),
                () -> assertEquals(stateBeforeRejection, describe(repository.getConsulate())));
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

    private List<Integer> nights(Consulate consulate) {
        return consulate.getNightLogs().stream().map(NightLog::getNight).toList();
    }

    private Path databasePath() {
        return temporaryDirectory.resolve(DATABASE_FILE_NAME);
    }
}
