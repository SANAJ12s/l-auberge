package ca.ulaval.glo4002.consulate.infrastructure.sqlite;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import ca.ulaval.glo4002.consulate.domain.Consulate;
import ca.ulaval.glo4002.consulate.domain.ConsulateStatus;
import ca.ulaval.glo4002.consulate.domain.dimensions.HomeDimension;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneEntryType;
import ca.ulaval.glo4002.consulate.domain.hearing.CrossingReport;
import ca.ulaval.glo4002.consulate.domain.hearing.FeeUnit;
import ca.ulaval.glo4002.consulate.domain.hearing.HearingReport;

import static ca.ulaval.glo4002.consulate.infrastructure.sqlite.SQLiteColumns.getMoney;

/**
 * Rebuilds the Consulate from its stored state without replaying any business
 * operation.
 */
class SQLiteConsulateReader {

    private static final String EXISTENCE_NUMBER = "existence_number";
    private static final String DIMENSION = "dimension";
    private static final String NIGHT = "night";
    private static final String POSITION = "position";

    private static final String SELECT_CONSULATE_SQL = """
            SELECT current_hearing, last_received_night, last_read_night FROM consulate WHERE id = 1
            """;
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
    private final SQLiteNightLogsPersistence nightLogsPersistence;
    private final SQLitePassageFilesPersistence passageFilesPersistence;
    private final SQLiteEntryRulesPersistence entryRulesPersistence;

    SQLiteConsulateReader(Connection connection) {
        this.connection = connection;
        this.nightLogsPersistence = new SQLiteNightLogsPersistence(connection);
        this.passageFilesPersistence = new SQLitePassageFilesPersistence(connection);
        this.entryRulesPersistence = new SQLiteEntryRulesPersistence(connection);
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
                    nightLogsPersistence.load(),
                    passageFilesPersistence.load(),
                    entryRulesPersistence.load(),
                    status,
                    readLastHearing());
        }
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
