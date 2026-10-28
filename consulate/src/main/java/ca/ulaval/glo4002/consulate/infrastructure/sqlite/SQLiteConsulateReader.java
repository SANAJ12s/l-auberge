package ca.ulaval.glo4002.consulate.infrastructure.sqlite;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import ca.ulaval.glo4002.consulate.domain.ArrivalFact;
import ca.ulaval.glo4002.consulate.domain.Consulate;
import ca.ulaval.glo4002.consulate.domain.ConsulateStatus;
import ca.ulaval.glo4002.consulate.domain.DepartureFact;
import ca.ulaval.glo4002.consulate.domain.Fact;
import ca.ulaval.glo4002.consulate.domain.FactType;
import ca.ulaval.glo4002.consulate.domain.Facts;
import ca.ulaval.glo4002.consulate.domain.NightLog;
import ca.ulaval.glo4002.consulate.domain.NightLogs;
import ca.ulaval.glo4002.consulate.domain.Species;
import ca.ulaval.glo4002.consulate.domain.dimensions.DimensionEntryRules;
import ca.ulaval.glo4002.consulate.domain.dimensions.HomeDimension;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.EntryRules;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.Lane;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneEntryType;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneStatus;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.Lanes;
import ca.ulaval.glo4002.consulate.domain.files.FileStatus;
import ca.ulaval.glo4002.consulate.domain.files.PassageFile;
import ca.ulaval.glo4002.consulate.domain.files.PassageFiles;
import ca.ulaval.glo4002.consulate.domain.hearing.CrossingReport;
import ca.ulaval.glo4002.consulate.domain.hearing.FeeUnit;
import ca.ulaval.glo4002.consulate.domain.hearing.HearingReport;

import static ca.ulaval.glo4002.consulate.infrastructure.sqlite.SQLiteColumns.getMoney;
import static ca.ulaval.glo4002.consulate.infrastructure.sqlite.SQLiteColumns.getNullableInteger;

/**
 * Rebuilds the Consulate from its stored state without replaying any business
 * operation.
 */
class SQLiteConsulateReader {

    private static final String EXISTENCE_NUMBER = "existence_number";
    private static final String DIMENSION = "dimension";
    private static final String MASS_KG = "mass_kg";
    private static final String SPECIES = "species";
    private static final String NIGHT = "night";
    private static final String POSITION = "position";

    private static final String SELECT_CONSULATE_SQL = """
            SELECT current_hearing, last_received_night, last_read_night FROM consulate WHERE id = 1
            """;
    private static final String SELECT_NIGHT_LOGS_SQL = "SELECT night FROM night_log ORDER BY position";
    private static final String SELECT_NIGHT_FACTS_SQL = """
            SELECT night, type, existence_number, dimension, mass_kg, species
            FROM night_fact ORDER BY night, position
            """;
    private static final String SELECT_PASSAGE_FILES_SQL = """
            SELECT existence_number, visit, dimension, mass_kg, species, opened_at_hearing, status,
                boarded_at_hearing, fee_paid
            FROM passage_file ORDER BY existence_number, visit
            """;
    private static final String SELECT_LANE_RULES_SQL = """
            SELECT dimension, lane, status, entry_quota, crossing_fee, waiting_travellers, departure_threshold
            FROM lane_rule WHERE kind = ? ORDER BY dimension, lane
            """;
    private static final String SELECT_PENDING_SUBMISSIONS_SQL = "SELECT dimension FROM pending_submission";
    private static final String SELECT_LAST_HEARING_SQL = "SELECT number FROM last_hearing WHERE id = 1";
    private static final String SELECT_LAST_HEARING_NIGHTS_SQL = """
            SELECT night FROM last_hearing_night ORDER BY position
            """;
    private static final String SELECT_LAST_CROSSINGS_SQL = """
            SELECT position, dimension, lane, entry_quota, quota_used, quota_lost, crossing_fee, fee_unit,
                fee_per_unit, collected
            FROM last_crossing ORDER BY position
            """;
    private static final String SELECT_LAST_CROSSING_TRAVELLERS_SQL = """
            SELECT crossing_position, existence_number
            FROM last_crossing_traveller ORDER BY crossing_position, position
            """;

    private final Connection connection;

    SQLiteConsulateReader(Connection connection) {
        this.connection = connection;
    }

    Consulate read() throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(SELECT_CONSULATE_SQL);
                ResultSet resultSet = statement.executeQuery()) {
            if (!resultSet.next()) {
                return new Consulate();
            }
            ConsulateStatus status = new ConsulateStatus(
                    resultSet.getInt("current_hearing"),
                    resultSet.getInt("last_received_night"),
                    resultSet.getInt("last_read_night"));

            return new Consulate(
                    readNightLogs(),
                    readPassageFiles(),
                    new DimensionEntryRules(
                            readLaneRules(SQLiteConsulateWriter.EFFECTIVE_RULES),
                            readPendingRules()),
                    status,
                    readLastHearing());
        }
    }

    private NightLogs readNightLogs() throws SQLException {
        Map<Integer, Facts> factsByNight = readFactsByNight();
        NightLogs nightLogs = new NightLogs();
        try (PreparedStatement statement = connection.prepareStatement(SELECT_NIGHT_LOGS_SQL);
                ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                int night = resultSet.getInt(NIGHT);
                nightLogs.add(new NightLog(night, factsByNight.getOrDefault(night, new Facts())));
            }
        }
        return nightLogs;
    }

    private Map<Integer, Facts> readFactsByNight() throws SQLException {
        Map<Integer, Facts> factsByNight = new HashMap<>();
        try (PreparedStatement statement = connection.prepareStatement(SELECT_NIGHT_FACTS_SQL);
                ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                factsByNight.computeIfAbsent(resultSet.getInt(NIGHT), night -> new Facts())
                        .addFact(toFact(resultSet));
            }
        }
        return factsByNight;
    }

    private Fact toFact(ResultSet resultSet) throws SQLException {
        String existenceNumber = resultSet.getString(EXISTENCE_NUMBER);
        return switch (FactType.valueOf(resultSet.getString("type"))) {
            case TRAVELLER_ADMITTED -> new ArrivalFact(
                    existenceNumber,
                    HomeDimension.valueOf(resultSet.getString(DIMENSION)),
                    resultSet.getInt(MASS_KG),
                    Species.valueOf(resultSet.getString(SPECIES)));
            case TRAVELLER_LEFT -> new DepartureFact(existenceNumber);
        };
    }

    private PassageFiles readPassageFiles() throws SQLException {
        PassageFiles passageFiles = new PassageFiles();
        try (PreparedStatement statement = connection.prepareStatement(SELECT_PASSAGE_FILES_SQL);
                ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                PassageFile file = new PassageFile(
                        resultSet.getString(EXISTENCE_NUMBER),
                        resultSet.getInt("visit"),
                        HomeDimension.valueOf(resultSet.getString(DIMENSION)),
                        resultSet.getInt(MASS_KG),
                        Species.valueOf(resultSet.getString(SPECIES)),
                        resultSet.getInt("opened_at_hearing"),
                        FileStatus.valueOf(resultSet.getString("status")),
                        getNullableInteger(resultSet, "boarded_at_hearing"),
                        getMoney(resultSet, "fee_paid"));
                passageFiles.computeIfAbsent(file.getExistenceNumber(), existenceNumber -> new ArrayList<>())
                        .add(file);
            }
        }
        return passageFiles;
    }

    private Map<HomeDimension, Lanes> readLaneRules(String kind) throws SQLException {
        Map<HomeDimension, Lanes> rules = new EnumMap<>(HomeDimension.class);
        try (PreparedStatement statement = connection.prepareStatement(SELECT_LANE_RULES_SQL)) {
            statement.setString(1, kind);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    LaneEntryType laneEntryType = LaneEntryType.valueOf(resultSet.getString("lane"));
                    LaneStatus laneStatus = LaneStatus.valueOf(resultSet.getString("status"));
                    Lane lane = new Lane(
                            laneEntryType,
                            laneStatus,
                            readEntryRules(resultSet, laneStatus),
                            resultSet.getInt("waiting_travellers"),
                            getNullableInteger(resultSet, "departure_threshold"));
                    rules.computeIfAbsent(HomeDimension.valueOf(resultSet.getString(DIMENSION)),
                            dimension -> new Lanes(List.of()))
                            .put(laneEntryType, lane);
                }
            }
        }
        return rules;
    }

    /**
     * A served lane always has a crossing fee, so it is rebuilt through the
     * constructor that requires one; a closed lane keeps its null rules.
     */
    private EntryRules readEntryRules(ResultSet resultSet, LaneStatus laneStatus) throws SQLException {
        Integer entryQuota = getNullableInteger(resultSet, "entry_quota");
        BigDecimal crossingFee = getMoney(resultSet, "crossing_fee");
        if (laneStatus == LaneStatus.SERVED) {
            return new EntryRules(entryQuota, crossingFee);
        }
        return EntryRules.restore(entryQuota, crossingFee);
    }

    /**
     * Databases written before pending_submission existed stored each pending
     * submission with the default closed lanes added. Submitted lanes are always
     * served, so the closed ones are dropped for those dimensions; an empty
     * submission then stays empty and closes every lane when applied.
     */
    private Map<HomeDimension, Lanes> readPendingRules() throws SQLException {
        Map<HomeDimension, Lanes> rules = readLaneRules(SQLiteConsulateWriter.PENDING_RULES);
        Set<HomeDimension> submittedDimensions = readPendingSubmissions();
        rules.forEach((dimension, lanes) -> {
            if (!submittedDimensions.contains(dimension)) {
                lanes.values().removeIf(lane -> !lane.isOpen());
            }
        });
        submittedDimensions.forEach(dimension -> rules.putIfAbsent(dimension, new Lanes(List.of())));
        return rules;
    }

    private Set<HomeDimension> readPendingSubmissions() throws SQLException {
        Set<HomeDimension> dimensions = EnumSet.noneOf(HomeDimension.class);
        try (PreparedStatement statement = connection.prepareStatement(SELECT_PENDING_SUBMISSIONS_SQL);
                ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                dimensions.add(HomeDimension.valueOf(resultSet.getString(DIMENSION)));
            }
        }
        return dimensions;
    }

    private HearingReport readLastHearing() throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(SELECT_LAST_HEARING_SQL);
                ResultSet resultSet = statement.executeQuery()) {
            if (!resultSet.next()) {
                return null;
            }
            return new HearingReport(resultSet.getInt("number"), readLastHearingNights(), readLastCrossings());
        }
    }

    private List<Integer> readLastHearingNights() throws SQLException {
        List<Integer> nights = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(SELECT_LAST_HEARING_NIGHTS_SQL);
                ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                nights.add(resultSet.getInt(NIGHT));
            }
        }
        return nights;
    }

    private List<CrossingReport> readLastCrossings() throws SQLException {
        Map<Integer, List<String>> travellersByCrossing = readLastCrossingTravellers();
        List<CrossingReport> crossings = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(SELECT_LAST_CROSSINGS_SQL);
                ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                crossings.add(new CrossingReport(
                        HomeDimension.valueOf(resultSet.getString(DIMENSION)),
                        LaneEntryType.valueOf(resultSet.getString("lane")),
                        resultSet.getInt("entry_quota"),
                        resultSet.getInt("quota_used"),
                        resultSet.getInt("quota_lost"),
                        travellersByCrossing.getOrDefault(resultSet.getInt(POSITION), List.of()),
                        getMoney(resultSet, "crossing_fee"),
                        FeeUnit.valueOf(resultSet.getString("fee_unit")),
                        getMoney(resultSet, "fee_per_unit"),
                        getMoney(resultSet, "collected")));
            }
        }
        return crossings;
    }

    private Map<Integer, List<String>> readLastCrossingTravellers() throws SQLException {
        Map<Integer, List<String>> travellersByCrossing = new HashMap<>();
        try (PreparedStatement statement = connection.prepareStatement(SELECT_LAST_CROSSING_TRAVELLERS_SQL);
                ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                travellersByCrossing.computeIfAbsent(resultSet.getInt("crossing_position"),
                        position -> new ArrayList<>())
                        .add(resultSet.getString(EXISTENCE_NUMBER));
            }
        }
        return travellersByCrossing;
    }
}
