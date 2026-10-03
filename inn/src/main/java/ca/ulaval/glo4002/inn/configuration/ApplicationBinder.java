package ca.ulaval.glo4002.inn.configuration;

import java.nio.file.Path;
import java.nio.file.Paths;

import org.glassfish.hk2.utilities.binding.AbstractBinder;

import ca.ulaval.glo4002.inn.application.InnService;
import ca.ulaval.glo4002.inn.domain.InnRepository;
import ca.ulaval.glo4002.inn.infrastructure.InnRepositoryInMemory;
import ca.ulaval.glo4002.inn.infrastructure.sqlite.SQLiteInnRepository;
import ca.ulaval.glo4002.inn.interfaces.rest.mappers.OrderMapper;
import jakarta.inject.Singleton;

public class ApplicationBinder extends AbstractBinder {

    private static final String PERSISTENCE_PROPERTY = "persistence";
    private static final String MEMORY_PERSISTENCE = "memory";
    private static final String SQLITE_PERSISTENCE = "sqlite";
    private static final Path SQLITE_DATABASE_PATH = Paths.get("inn.db");

    @Override
    protected void configure() {
        bind(createInnRepository()).to(InnRepository.class);
        bind(InnService.class).to(InnService.class).in(Singleton.class);
        bind(OrderMapper.class).to(OrderMapper.class).in(Singleton.class);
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
