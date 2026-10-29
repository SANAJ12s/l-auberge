package ca.ulaval.glo4002.inn.infrastructure.sqlite;

import java.nio.file.Path;

import org.junit.jupiter.api.io.TempDir;

import ca.ulaval.glo4002.inn.domain.InnRepository;
import ca.ulaval.glo4002.inn.domain.InnRepositoryTest;

class SQLiteInnRepositoryTest extends InnRepositoryTest {

    private static final String DATABASE_FILE_NAME = "inn.db";

    @TempDir
    private Path temporaryDirectory;

    @Override
    protected InnRepository createInnRepository() {
        return new SQLiteInnRepository(temporaryDirectory.resolve(DATABASE_FILE_NAME));
    }

    @Override
    protected InnRepository reopenInnRepository() {
        return new SQLiteInnRepository(temporaryDirectory.resolve(DATABASE_FILE_NAME));
    }
}
