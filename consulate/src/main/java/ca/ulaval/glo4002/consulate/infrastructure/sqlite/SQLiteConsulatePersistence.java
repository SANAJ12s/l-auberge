package ca.ulaval.glo4002.consulate.infrastructure.sqlite;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import ca.ulaval.glo4002.consulate.domain.Consulate;
import ca.ulaval.glo4002.consulate.domain.ConsulateStatus;

class SQLiteConsulatePersistence {

    private static final String DELETE_CONSULATE_SQL = "DELETE FROM consulate";

    private static final String SELECT_CONSULATE_SQL = """
            SELECT current_hearing, last_received_night, last_read_night FROM consulate WHERE id = 1
            """;
    private static final String INSERT_CONSULATE_SQL = """
            INSERT INTO consulate (id, current_hearing, last_received_night, last_read_night)
            VALUES (1, ?, ?, ?)
            """;

    private final Connection connection;
    private final SQLiteNightLogArchivePersistence nightLogArchivePersistence;
    private final SQLitePassageFileArchivePersistence passageFileArchivePersistence;
    private final SQLiteDimensionEntryRulesPersistence dimensionEntryRulesPersistence;
    private final SQLiteHearingReportPersistence hearingReportPersistence;

    SQLiteConsulatePersistence(Connection connection) {
        this.connection = connection;
        this.nightLogArchivePersistence = new SQLiteNightLogArchivePersistence(connection);
        this.passageFileArchivePersistence = new SQLitePassageFileArchivePersistence(connection);
        this.dimensionEntryRulesPersistence = new SQLiteDimensionEntryRulesPersistence(connection);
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
                    nightLogArchivePersistence.load(),
                    passageFileArchivePersistence.load(),
                    dimensionEntryRulesPersistence.load(),
                    status,
                    hearingReportPersistence.load());
        }
    }

    void save(Consulate consulate) throws SQLException {
        deleteAll();
        saveStatus(consulate.getStatus());
        nightLogArchivePersistence.save(consulate.getNightLogs());
        passageFileArchivePersistence.save(consulate.getPassageFiles());
        dimensionEntryRulesPersistence.save(consulate.getEffectiveRules(), consulate.getPendingRules());
        if (consulate.findLastHearingReport().isPresent()) {
            hearingReportPersistence.save(consulate.findLastHearingReport().get());
        }
    }

    private void deleteAll() throws SQLException {
        hearingReportPersistence.deleteAll();
        dimensionEntryRulesPersistence.deleteAll();
        passageFileArchivePersistence.deleteAll();
        nightLogArchivePersistence.deleteAll();
        try (Statement statement = connection.createStatement()) {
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
