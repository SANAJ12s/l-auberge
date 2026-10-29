package ca.ulaval.glo4002.consulate.infrastructure.sqlite;

import java.nio.file.Path;

import org.junit.jupiter.api.io.TempDir;

import ca.ulaval.glo4002.consulate.domain.ConsulateRepository;
import ca.ulaval.glo4002.consulate.domain.ConsulateRepositoryTest;

class SQLiteConsulateRepositoryTest extends ConsulateRepositoryTest {

    private static final String DATABASE_FILE_NAME = "consulate.db";

    @TempDir
    private Path temporaryDirectory;

    @Override
    protected ConsulateRepository createConsulateRepository() {
        return new SQLiteConsulateRepository(temporaryDirectory.resolve(DATABASE_FILE_NAME));
    }

    @Override
    protected ConsulateRepository reopenConsulateRepository() {
        return new SQLiteConsulateRepository(temporaryDirectory.resolve(DATABASE_FILE_NAME));
    }
}
