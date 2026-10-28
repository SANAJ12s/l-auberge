package ca.ulaval.glo4002.consulate.infrastructure.sqlite;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import ca.ulaval.glo4002.consulate.domain.ArrivalFact;
import ca.ulaval.glo4002.consulate.domain.Consulate;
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
import ca.ulaval.glo4002.consulate.domain.files.PassageFile;

/**
 * Fixtures shared by the SQLite consulate persistence tests.
 */
final class ConsulateTestFixtures {

    static final String HEAVY_CURRENT_TRAVELLER = "EX-C1";
    static final String WAITING_CURRENT_TRAVELLER = "EX-C2";
    static final String RETURNING_TRAVELLER = "EX-P1";

    private static final int FIRST_NIGHT = 1;
    private static final int SECOND_NIGHT = 2;
    private static final int A_MASS_KG = 75;
    private static final String STAYING_TRAVELLER = "EX-S1";

    private ConsulateTestFixtures() {
    }

    static Consulate createConsulateWithHistory() {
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

    static Consulate createConsulateWithOpenLanes() {
        Consulate consulate = new Consulate();
        consulate.submitRules(HomeDimension.SALARIA,
                lanes(portal(2, "100.00"), current(200, "1000.00"), convoy(4, "100.00")));
        consulate.submitRules(HomeDimension.NIMBE,
                lanes(portal(2, "100.00"), current(200, "1000.00"), convoy(4, "100.00")));
        consulate.addNightLog(new NightLog(FIRST_NIGHT, new Facts()));
        consulate.executeHearing();
        consulate.addNightLog(new NightLog(SECOND_NIGHT, new Facts()));
        return consulate;
    }

    static Lanes lanes(Lane... servedLanes) {
        return new Lanes(List.of(servedLanes));
    }

    static Lane portal(int quota, String fee) {
        return new Lane(LaneEntryType.PORTAL, new EntryRules(quota, new BigDecimal(fee)));
    }

    static Lane current(int quota, String fee) {
        return new Lane(LaneEntryType.CURRENT, new EntryRules(quota, new BigDecimal(fee)));
    }

    static Lane convoy(int quota, String fee) {
        return new Lane(LaneEntryType.CONVOY, new EntryRules(quota, new BigDecimal(fee)));
    }

    private static void admitAndLeave(Facts facts, String existenceNumber, HomeDimension dimension, int massKg,
            Species species) {
        facts.addFact(new ArrivalFact(existenceNumber, dimension, massKg, species));
        facts.addFact(new DepartureFact(existenceNumber));
    }

    /**
     * Describes the whole aggregate. Ordered collections keep their order,
     * unordered ones (files, lanes) are sorted and ignored facts are skipped.
     */
    static List<String> describe(Consulate consulate) {
        List<String> description = new ArrayList<>();
        description.add("status " + consulate.getStatus());
        consulate.getNightLogs()
                .forEach(nightLog -> description.add("night " + nightLog.getNight() + " "
                        + nightLog.getFacts()
                                .stream()
                                .filter(Objects::nonNull)
                                .map(ConsulateTestFixtures::describe)
                                .toList()));
        description.addAll(consulate.getPassageFiles().stream().map(ConsulateTestFixtures::describe).sorted().toList());
        description.addAll(describe("effective", consulate.getEffectiveRules()));
        description.add("pending dimensions " + consulate.getPendingRules().keySet().stream().sorted().toList());
        description.addAll(describe("pending", consulate.getPendingRules()));
        description.add("last hearing " + consulate.findLastHearingReport().map(Object::toString).orElse("none"));
        return description;
    }

    static String describe(PassageFile file) {
        return "file " + file.getExistenceNumber() + " " + file.getVisit() + " " + file.getDimension() + " "
                + file.getMassKg() + " " + file.getSpecies() + " " + file.getOpenedAtHearing() + " "
                + file.getStatus() + " " + file.getBoardedAtHearing() + " " + file.getFeePaid();
    }

    private static String describe(Fact fact) {
        if (fact instanceof ArrivalFact arrival) {
            return "admitted " + arrival.getExistenceNumber() + " " + arrival.getHomeDimension() + " "
                    + arrival.getMassKg() + " " + arrival.getSpecies();
        }
        if (fact instanceof DepartureFact departure) {
            return "left " + departure.getExistenceNumber();
        }
        return "ignored fact";
    }

    private static List<String> describe(String kind, Map<HomeDimension, Lanes> rules) {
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
}
