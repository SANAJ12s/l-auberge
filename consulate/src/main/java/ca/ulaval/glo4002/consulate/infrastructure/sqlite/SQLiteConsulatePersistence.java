package ca.ulaval.glo4002.consulate.infrastructure.sqlite;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

import ca.ulaval.glo4002.consulate.domain.Consulate;
import ca.ulaval.glo4002.consulate.domain.ConsulateStatus;

/**
 * Rebuilds the Consulate from its stored state without replaying any business
 * operation, and replaces that stored state, with the connection of the current
 * transaction.
 */
class SQLiteConsulatePersistence {

    private static final List<String> TABLES_DELETED_BEFORE_PASSAGE_FILES = List.of(
            "last_crossing_traveller",
            "last_crossing",
            "last_hearing_night",
            "last_hearing",
            "lane_rule",
            "pending_submission");
    private static final String DELETE_CONSULATE_SQL = "DELETE FROM consulate";

    private static final String SELECT_CONSULATE_SQL = """
            SELECT current_hearing, last_received_night, last_read_night FROM consulate WHERE id = 1
            """;
    private static final String INSERT_CONSULATE_SQL = """
            INSERT INTO consulate (id, current_hearing, last_received_night, last_read_night)
            VALUES (1, ?, ?, ?)
            """;

    private final Connection connection;
    private final SQLiteNightLogsPersistence nightLogsPersistence;
    private final SQLitePassageFilesPersistence passageFilesPersistence;
    private final SQLiteEntryRulesPersistence entryRulesPersistence;
    private final SQLiteHearingReportPersistence hearingReportPersistence;

    SQLiteConsulatePersistence(Connection connection) {
        this.connection = connection;
        this.nightLogsPersistence = new SQLiteNightLogsPersistence(connection);
        this.passageFilesPersistence = new SQLitePassageFilesPersistence(connection);
        this.entryRulesPersistence = new SQLiteEntryRulesPersistence(connection);
        this.hearingReportPersistence = new SQLiteHearingReportPersistence(connection);
    }

    Consulate load() throws SQLException {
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
                    hearingReportPersistence.load());
        }
    }

    void save(Consulate consulate) throws SQLException {
        deleteAll();
        saveStatus(consulate.getStatus());
        nightLogsPersistence.save(consulate.getNightLogs());
        passageFilesPersistence.save(consulate.getPassageFiles());
        entryRulesPersistence.save(consulate.getEffectiveRules(), consulate.getPendingRules());
        if (consulate.findLastHearingReport().isPresent()) {
            hearingReportPersistence.save(consulate.findLastHearingReport().get());
        }
    }

    private void deleteAll() throws SQLException {
        try (Statement statement = connection.createStatement()) {
            for (String table : TABLES_DELETED_BEFORE_PASSAGE_FILES) {
                statement.executeUpdate("DELETE FROM " + table);
            }
            passageFilesPersistence.deleteAll();
            nightLogsPersistence.deleteAll();
            statement.executeUpdate(DELETE_CONSULATE_SQL);
        }
    }

    private void saveStatus(ConsulateStatus status) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(INSERT_CONSULATE_SQL)) {
            statement.setInt(1, status.currentHearing());
            statement.setInt(2, status.lastReceivedNight());
            statement.setInt(3, status.lastReadNight());
            statement.executeUpdate();
        }
    }
}
