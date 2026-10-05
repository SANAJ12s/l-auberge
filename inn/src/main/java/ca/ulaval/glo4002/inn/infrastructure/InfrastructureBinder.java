package ca.ulaval.glo4002.inn.infrastructure;

import java.nio.file.Path;
import java.nio.file.Paths;

import org.glassfish.hk2.utilities.binding.AbstractBinder;

import ca.ulaval.glo4002.inn.domain.InnRepository;
import ca.ulaval.glo4002.inn.infrastructure.sqlite.SQLiteInnRepository;
import jakarta.inject.Singleton;

public class InfrastructureBinder extends AbstractBinder {

    private static final String PERSISTENCE_PROPERTY = "persistence";
    private static final String MEMORY_PERSISTENCE = "memory";
    private static final String SQLITE_PERSISTENCE = "sqlite";
    private static final Path SQLITE_DATABASE_PATH = Paths.get("inn.db");

    @Override
    protected void configure() {
        bind(createInnRepository()).to(InnRepository.class);
    }

    private InnRepository createInnRepository() {
        String persistence = System.getProperty(PERSISTENCE_PROPERTY, MEMORY_PERSISTENCE);

        return switch (persistence) {
            case MEMORY_PERSISTENCE -> new InnRepositoryInMemory();

            case SQLITE_PERSISTENCE -> new SQLiteInnRepository(SQLITE_DATABASE_PATH);
            default -> throw new IllegalArgumentException("Unknown persistence mode: " + persistence);
        };
    }
}
