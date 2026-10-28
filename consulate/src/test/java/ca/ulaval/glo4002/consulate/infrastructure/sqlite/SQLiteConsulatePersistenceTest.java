package ca.ulaval.glo4002.consulate.infrastructure.sqlite;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.concurrent.CompletableFuture;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import ca.ulaval.glo4002.consulate.domain.Consulate;
import ca.ulaval.glo4002.consulate.domain.Facts;
import ca.ulaval.glo4002.consulate.domain.NightLog;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class SQLiteConsulatePersistenceTest {

    private static final long WRITER_HEAD_START_MILLIS = 200;

    @TempDir
    private Path temporaryDirectory;

    @Test
    void givenSaveDuringReadTransaction_whenReadingAllTables_thenReadSeesOneConsistentSnapshot() throws Exception {
        Path databasePath = temporaryDirectory.resolve("consulate.db");
        SQLiteConsulateRepository repository = new SQLiteConsulateRepository(databasePath);
        repository.save(consulateAfterHearings(1));
        Consulate newerConsulate = consulateAfterHearings(2);

        Consulate readConsulate;
        CompletableFuture<Void> concurrentSave;
        try (Connection connection = new SQLiteConnectionFactory(databasePath).openConnection()) {
            connection.setAutoCommit(false);
            try (Statement statement = connection.createStatement();
                    ResultSet resultSet = statement.executeQuery("SELECT current_hearing FROM consulate")) {
                resultSet.next();
            }

            concurrentSave = CompletableFuture.runAsync(() -> repository.save(newerConsulate));
            Thread.sleep(WRITER_HEAD_START_MILLIS);
            readConsulate = new SQLiteConsulatePersistence(connection).load();
            assertFalse(concurrentSave.isDone());
            connection.commit();
        }
        concurrentSave.join();

        Consulate consulateAfterSave = repository.getConsulate();
        assertAll(
                () -> assertEquals(1, readConsulate.getCurrentHearing()),
                () -> assertEquals(1, readConsulate.getLastHearingReport().number()),
                () -> assertEquals(1, readConsulate.getNightLogs().size()),
                () -> assertEquals(2, consulateAfterSave.getCurrentHearing()),
                () -> assertEquals(2, consulateAfterSave.getLastHearingReport().number()),
                () -> assertEquals(2, consulateAfterSave.getNightLogs().size()));
    }

    private Consulate consulateAfterHearings(int hearings) {
        Consulate consulate = new Consulate();
        for (int night = 1; night <= hearings; night++) {
            consulate.addNightLog(new NightLog(night, new Facts()));
            consulate.executeHearing();
        }
        return consulate;
    }
}
