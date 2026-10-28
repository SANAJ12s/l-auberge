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

    private static final int FIRST_NIGHT = 1;
    private static final int SECOND_NIGHT = 2;

    private ConsulateTestFixtures() {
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
