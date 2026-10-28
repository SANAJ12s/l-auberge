package ca.ulaval.glo4002.consulate.infrastructure.sqlite;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import ca.ulaval.glo4002.consulate.domain.dimensions.HomeDimension;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneEntryType;
import ca.ulaval.glo4002.consulate.domain.hearing.CrossingReport;
import ca.ulaval.glo4002.consulate.domain.hearing.FeeUnit;
import ca.ulaval.glo4002.consulate.domain.hearing.HearingReport;

import static ca.ulaval.glo4002.consulate.infrastructure.sqlite.SQLiteColumns.getMoney;
import static ca.ulaval.glo4002.consulate.infrastructure.sqlite.SQLiteColumns.setMoney;

/**
 * Loads and saves the report of the last hearing as it was produced, with the
 * connection of the current transaction.
 */
class SQLiteHearingReportPersistence {

    private static final String EXISTENCE_NUMBER = "existence_number";
    private static final String DIMENSION = "dimension";
    private static final String NIGHT = "night";
    private static final String POSITION = "position";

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
    private static final String INSERT_LAST_HEARING_SQL = "INSERT INTO last_hearing (id, number) VALUES (1, ?)";
    private static final String INSERT_LAST_HEARING_NIGHT_SQL = """
            INSERT INTO last_hearing_night (position, night) VALUES (?, ?)
            """;
    private static final String INSERT_LAST_CROSSING_SQL = """
            INSERT INTO last_crossing (position, dimension, lane, entry_quota, quota_used, quota_lost, crossing_fee,
                fee_unit, fee_per_unit, collected)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;
    private static final String INSERT_LAST_CROSSING_TRAVELLER_SQL = """
            INSERT INTO last_crossing_traveller (crossing_position, position, existence_number) VALUES (?, ?, ?)
            """;
    private static final List<String> LAST_HEARING_TABLES_IN_DELETION_ORDER = List.of(
            "last_crossing_traveller",
            "last_crossing",
            "last_hearing_night",
            "last_hearing");

    private final Connection connection;

    SQLiteHearingReportPersistence(Connection connection) {
        this.connection = connection;
    }

    HearingReport load() throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(SELECT_LAST_HEARING_SQL);
                ResultSet resultSet = statement.executeQuery()) {
            if (!resultSet.next()) {
                return null;
            }
            return new HearingReport(resultSet.getInt("number"), loadLastHearingNights(), loadLastCrossings());
        }
    }

    void save(HearingReport report) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(INSERT_LAST_HEARING_SQL)) {
            statement.setInt(1, report.number());
            statement.executeUpdate();
        }
        try (PreparedStatement statement = connection.prepareStatement(INSERT_LAST_HEARING_NIGHT_SQL)) {
            for (int position = 0; position < report.nightsRead().size(); position++) {
                statement.setInt(1, position);
                statement.setInt(2, report.nightsRead().get(position));
                statement.addBatch();
            }
            statement.executeBatch();
        }
        saveLastCrossings(report.crossings());
    }

    void deleteAll() throws SQLException {
        try (Statement statement = connection.createStatement()) {
            for (String table : LAST_HEARING_TABLES_IN_DELETION_ORDER) {
                statement.executeUpdate("DELETE FROM " + table);
            }
        }
    }

    private List<Integer> loadLastHearingNights() throws SQLException {
        List<Integer> nights = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(SELECT_LAST_HEARING_NIGHTS_SQL);
                ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                nights.add(resultSet.getInt(NIGHT));
            }
        }
        return nights;
    }

    private List<CrossingReport> loadLastCrossings() throws SQLException {
        Map<Integer, List<String>> travellersByCrossing = loadLastCrossingTravellers();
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

    private Map<Integer, List<String>> loadLastCrossingTravellers() throws SQLException {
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

    private void saveLastCrossings(List<CrossingReport> crossings) throws SQLException {
        try (PreparedStatement crossingStatement = connection.prepareStatement(INSERT_LAST_CROSSING_SQL);
                PreparedStatement travellerStatement = connection.prepareStatement(
                        INSERT_LAST_CROSSING_TRAVELLER_SQL)) {
            for (int position = 0; position < crossings.size(); position++) {
                CrossingReport crossing = crossings.get(position);
                crossingStatement.setInt(1, position);
                crossingStatement.setString(2, crossing.dimension().name());
                crossingStatement.setString(3, crossing.lane().name());
                crossingStatement.setInt(4, crossing.entryQuota());
                crossingStatement.setInt(5, crossing.quotaUsed());
                crossingStatement.setInt(6, crossing.quotaLost());
                setMoney(crossingStatement, 7, crossing.crossingFee());
                crossingStatement.setString(8, crossing.feeUnit().name());
                setMoney(crossingStatement, 9, crossing.feePerUnit());
                setMoney(crossingStatement, 10, crossing.collected());
                crossingStatement.addBatch();
                addBoardedTravellers(travellerStatement, position, crossing.boardedTravellers());
            }
            crossingStatement.executeBatch();
            travellerStatement.executeBatch();
        }
    }

    private void addBoardedTravellers(PreparedStatement statement, int crossingPosition,
            List<String> boardedTravellers) throws SQLException {
        for (int position = 0; position < boardedTravellers.size(); position++) {
            statement.setInt(1, crossingPosition);
            statement.setInt(2, position);
            statement.setString(3, boardedTravellers.get(position));
            statement.addBatch();
        }
    }
}
