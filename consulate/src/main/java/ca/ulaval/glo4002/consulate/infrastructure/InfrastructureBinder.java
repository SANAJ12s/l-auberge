package ca.ulaval.glo4002.consulate.infrastructure;

import java.nio.file.Paths;

import org.glassfish.hk2.utilities.binding.AbstractBinder;

import ca.ulaval.glo4002.consulate.domain.ConsulateRepository;
import ca.ulaval.glo4002.consulate.infrastructure.sqlite.SQLiteConsulateRepository;

public class InfrastructureBinder extends AbstractBinder {

    private static final String PERSISTENCE_PROPERTY = "persistence";
    private static final String MEMORY_PERSISTENCE = "memory";
    private static final String SQLITE_PERSISTENCE = "sqlite";
    private static final String SQLITE_DATABASE_PATH_PROPERTY = "consulate.sqlite.path";
    private static final String DEFAULT_SQLITE_DATABASE_PATH = "consulate.db";

    @Override
    protected void configure() {
        bind(createConsulateRepository()).to(ConsulateRepository.class);
    }

    private ConsulateRepository createConsulateRepository() {
        String persistence = System.getProperty(PERSISTENCE_PROPERTY, MEMORY_PERSISTENCE);

        return switch (persistence) {
            case MEMORY_PERSISTENCE -> new ConsulateRepositoryInMemory();
            case SQLITE_PERSISTENCE -> new SQLiteConsulateRepository(
                    Paths.get(System.getProperty(SQLITE_DATABASE_PATH_PROPERTY, DEFAULT_SQLITE_DATABASE_PATH)));
            default -> throw new IllegalArgumentException("Unknown persistence mode: " + persistence);
        };
    }
}
