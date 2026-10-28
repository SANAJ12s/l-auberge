package ca.ulaval.glo4002.consulate.infrastructure.sqlite;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

import ca.ulaval.glo4002.consulate.domain.Consulate;
import ca.ulaval.glo4002.consulate.domain.ConsulateStatus;

class SQLiteConsulateWriter {

    private static final List<String> TABLES_IN_DELETION_ORDER = List.of(
            "last_crossing_traveller",
            "last_crossing",
            "last_hearing_night",
            "last_hearing",
            "lane_rule",
            "pending_submission",
            "passage_file",
            "night_fact",
            "night_log",
            "consulate");

    private static final String INSERT_CONSULATE_SQL = """
            INSERT INTO consulate (id, current_hearing, last_received_night, last_read_night)
            VALUES (1, ?, ?, ?)
            """;

    private final Connection connection;
    private final SQLiteNightLogsPersistence nightLogsPersistence;
    private final SQLitePassageFilesPersistence passageFilesPersistence;
    private final SQLiteEntryRulesPersistence entryRulesPersistence;
    private final SQLiteHearingReportPersistence hearingReportPersistence;

    SQLiteConsulateWriter(Connection connection) {
        this.connection = connection;
        this.nightLogsPersistence = new SQLiteNightLogsPersistence(connection);
        this.passageFilesPersistence = new SQLitePassageFilesPersistence(connection);
        this.entryRulesPersistence = new SQLiteEntryRulesPersistence(connection);
        this.hearingReportPersistence = new SQLiteHearingReportPersistence(connection);
    }

    void write(Consulate consulate) throws SQLException {
        deleteAll();
        writeStatus(consulate.getStatus());
        nightLogsPersistence.save(consulate.getNightLogs());
        passageFilesPersistence.save(consulate.getPassageFiles());
        entryRulesPersistence.save(consulate.getEffectiveRules(), consulate.getPendingRules());
        if (consulate.findLastHearingReport().isPresent()) {
            hearingReportPersistence.save(consulate.findLastHearingReport().get());
        }
    }

    private void deleteAll() throws SQLException {
        try (Statement statement = connection.createStatement()) {
            for (String table : TABLES_IN_DELETION_ORDER) {
                statement.executeUpdate("DELETE FROM " + table);
            }
        }
    }

    private void writeStatus(ConsulateStatus status) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(INSERT_CONSULATE_SQL)) {
            statement.setInt(1, status.currentHearing());
            statement.setInt(2, status.lastReceivedNight());
            statement.setInt(3, status.lastReadNight());
            statement.executeUpdate();
        }
    }
}
