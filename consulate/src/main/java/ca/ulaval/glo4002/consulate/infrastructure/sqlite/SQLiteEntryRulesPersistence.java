package ca.ulaval.glo4002.consulate.infrastructure.sqlite;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import ca.ulaval.glo4002.consulate.domain.Piece;
import ca.ulaval.glo4002.consulate.domain.dimensions.DimensionEntryRules;
import ca.ulaval.glo4002.consulate.domain.dimensions.HomeDimension;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.EntryRules;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.Lane;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneEntryType;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneStatus;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.Lanes;

import static ca.ulaval.glo4002.consulate.infrastructure.sqlite.SQLiteColumns.getMoney;
import static ca.ulaval.glo4002.consulate.infrastructure.sqlite.SQLiteColumns.getNullableInteger;
import static ca.ulaval.glo4002.consulate.infrastructure.sqlite.SQLiteColumns.setMoney;
import static ca.ulaval.glo4002.consulate.infrastructure.sqlite.SQLiteColumns.setNullableInteger;

class SQLiteEntryRulesPersistence {

    private static final String EFFECTIVE_RULES = "EFFECTIVE";
    private static final String PENDING_RULES = "PENDING";
    private static final String DIMENSION = "dimension";

    private static final String SELECT_LANE_RULES_SQL = """
            SELECT dimension, lane, status, entry_quota, crossing_fee, waiting_travellers, departure_threshold
            FROM lane_rule WHERE kind = ? ORDER BY dimension, lane
            """;
    private static final String SELECT_PENDING_SUBMISSIONS_SQL = "SELECT dimension FROM pending_submission";
    private static final String INSERT_LANE_RULE_SQL = """
            INSERT INTO lane_rule (kind, dimension, lane, status, entry_quota, crossing_fee, waiting_travellers,
                departure_threshold)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """;
    private static final String INSERT_PENDING_SUBMISSION_SQL = "INSERT INTO pending_submission (dimension) VALUES (?)";
    private static final String DELETE_LANE_RULES_SQL = "DELETE FROM lane_rule";
    private static final String DELETE_PENDING_SUBMISSIONS_SQL = "DELETE FROM pending_submission";

    private final Connection connection;

    SQLiteEntryRulesPersistence(Connection connection) {
        this.connection = connection;
    }

    DimensionEntryRules load() throws SQLException {
        return new DimensionEntryRules(loadLaneRules(EFFECTIVE_RULES), loadPendingRules());
    }

    void save(Map<HomeDimension, Lanes> effectiveRules, Map<HomeDimension, Lanes> pendingRules)
            throws SQLException {
        saveLaneRules(EFFECTIVE_RULES, effectiveRules);
        saveLaneRules(PENDING_RULES, pendingRules);
        savePendingSubmissions(pendingRules.keySet());
    }

    void deleteAll() throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate(DELETE_LANE_RULES_SQL);
            statement.executeUpdate(DELETE_PENDING_SUBMISSIONS_SQL);
        }
    }

    private Map<HomeDimension, Lanes> loadLaneRules(String kind) throws SQLException {
        Map<HomeDimension, List<Lane>> lanesByDimension = new EnumMap<>(HomeDimension.class);
        try (PreparedStatement statement = connection.prepareStatement(SELECT_LANE_RULES_SQL)) {
            statement.setString(1, kind);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    LaneEntryType laneEntryType = LaneEntryType.valueOf(resultSet.getString("lane"));
                    LaneStatus laneStatus = LaneStatus.valueOf(resultSet.getString("status"));
                    Lane lane = new Lane(
                            laneEntryType,
                            laneStatus,
                            loadEntryRules(resultSet, laneStatus),
                            resultSet.getInt("waiting_travellers"),
                            getNullableInteger(resultSet, "departure_threshold"));
                    lanesByDimension.computeIfAbsent(HomeDimension.valueOf(resultSet.getString(DIMENSION)),
                            dimension -> new ArrayList<>())
                            .add(lane);
                }
            }
        }
        Map<HomeDimension, Lanes> rules = new EnumMap<>(HomeDimension.class);
        lanesByDimension.forEach((dimension, lanes) -> rules.put(dimension, new Lanes(lanes)));
        return rules;
    }

    private EntryRules loadEntryRules(ResultSet resultSet, LaneStatus laneStatus) throws SQLException {
        Integer entryQuota = getNullableInteger(resultSet, "entry_quota");
        Piece crossingFee = getMoney(resultSet, "crossing_fee");
        if (laneStatus == LaneStatus.SERVED) {
            return new EntryRules(entryQuota, crossingFee);
        }
        return EntryRules.restore(entryQuota, crossingFee);
    }

    private Map<HomeDimension, Lanes> loadPendingRules() throws SQLException {
        Map<HomeDimension, Lanes> rules = loadLaneRules(PENDING_RULES);
        Set<HomeDimension> submittedDimensions = loadPendingSubmissions();
        rules.replaceAll((dimension, lanes) -> submittedDimensions.contains(dimension)
                ? lanes
                : new Lanes(lanes.getOpenLanes()));
        submittedDimensions.forEach(dimension -> rules.putIfAbsent(dimension, new Lanes(List.of())));
        return rules;
    }

    private Set<HomeDimension> loadPendingSubmissions() throws SQLException {
        Set<HomeDimension> dimensions = EnumSet.noneOf(HomeDimension.class);
        try (PreparedStatement statement = connection.prepareStatement(SELECT_PENDING_SUBMISSIONS_SQL);
                ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                dimensions.add(HomeDimension.valueOf(resultSet.getString(DIMENSION)));
            }
        }
        return dimensions;
    }

    private void saveLaneRules(String kind, Map<HomeDimension, Lanes> rules) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(INSERT_LANE_RULE_SQL)) {
            for (Map.Entry<HomeDimension, Lanes> dimensionRules : rules.entrySet()) {
                for (Lane lane : dimensionRules.getValue().getLanes()) {
                    statement.setString(1, kind);
                    statement.setString(2, dimensionRules.getKey().name());
                    statement.setString(3, lane.getLaneEntryType().name());
                    statement.setString(4, lane.getLaneStatus().name());
                    setNullableInteger(statement, 5, lane.getEntryRules().getEntryQuota());
                    setMoney(statement, 6, lane.getEntryRules().getCrossingFee());
                    statement.setInt(7, lane.getWaitingTravellers());
                    setNullableInteger(statement, 8, lane.getDepartureThreshold());
                    statement.addBatch();
                }
            }
            statement.executeBatch();
        }
    }

    private void savePendingSubmissions(Set<HomeDimension> dimensions) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(INSERT_PENDING_SUBMISSION_SQL)) {
            for (HomeDimension dimension : dimensions) {
                statement.setString(1, dimension.name());
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }
}
