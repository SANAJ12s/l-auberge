package ca.ulaval.glo4002.inn.infrastructure;

import java.nio.file.Path;

import org.glassfish.hk2.utilities.binding.AbstractBinder;

import ca.ulaval.glo4002.inn.domain.InnRepository;
import ca.ulaval.glo4002.inn.domain.nightLog.ConsulateGateway;
import ca.ulaval.glo4002.inn.infrastructure.consulate.FactMapper;
import ca.ulaval.glo4002.inn.infrastructure.consulate.HttpConsulateGateway;
import ca.ulaval.glo4002.inn.infrastructure.consulate.NightLogsMapper;
import ca.ulaval.glo4002.inn.infrastructure.sqlite.SQLiteInnRepository;

public class InfrastructureBinder extends AbstractBinder {

    private static final String PERSISTENCE_PROPERTY = "persistence";
    private static final String MEMORY_PERSISTENCE = "memory";
    private static final String SQLITE_PERSISTENCE = "sqlite";
    private static final Path SQLITE_DATABASE_PATH = Path.of("inn.db");
    private static final String CONSULATE_URL_PROPERTY = "consulate.url";
    private static final String DEFAULT_CONSULATE_URL = "http://localhost:9092";
    private static final String ORIGIN_SECRET_VARIABLE = "ORIGIN_SECRET";

    @Override
    protected void configure() {
        bind(createInnRepository()).to(InnRepository.class);
        bind(new HttpConsulateGateway(System.getProperty(CONSULATE_URL_PROPERTY, DEFAULT_CONSULATE_URL),
                new NightLogsMapper(new FactMapper()), System.getenv(ORIGIN_SECRET_VARIABLE)))
                .to(ConsulateGateway.class);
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
