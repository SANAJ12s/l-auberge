package ca.ulaval.glo4002.consulate.infrastructure.sqlite;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import ca.ulaval.glo4002.consulate.domain.Consulate;
import ca.ulaval.glo4002.consulate.domain.ConsulateStatus;

/**
 * Rebuilds the Consulate from its stored state without replaying any business
 * operation.
 */
class SQLiteConsulateReader {

    private static final String SELECT_CONSULATE_SQL = """
            SELECT current_hearing, last_received_night, last_read_night FROM consulate WHERE id = 1
            """;

    private final Connection connection;
    private final SQLiteNightLogsPersistence nightLogsPersistence;
    private final SQLitePassageFilesPersistence passageFilesPersistence;
    private final SQLiteEntryRulesPersistence entryRulesPersistence;
    private final SQLiteHearingReportPersistence hearingReportPersistence;

    SQLiteConsulateReader(Connection connection) {
        this.connection = connection;
        this.nightLogsPersistence = new SQLiteNightLogsPersistence(connection);
        this.passageFilesPersistence = new SQLitePassageFilesPersistence(connection);
        this.entryRulesPersistence = new SQLiteEntryRulesPersistence(connection);
        this.hearingReportPersistence = new SQLiteHearingReportPersistence(connection);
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
                    hearingReportPersistence.load());
        }
    }
}
