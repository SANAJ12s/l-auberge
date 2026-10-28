package ca.ulaval.glo4002.consulate.infrastructure.sqlite;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Properties;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.sqlite.SQLiteConfig;
import org.sqlite.jdbc4.JDBC4Connection;

import ca.ulaval.glo4002.consulate.application.ConsulateService;
import ca.ulaval.glo4002.consulate.domain.ArrivalFact;
import ca.ulaval.glo4002.consulate.domain.Consulate;
import ca.ulaval.glo4002.consulate.domain.ConsulateStatus;
import ca.ulaval.glo4002.consulate.domain.DepartureFact;
import ca.ulaval.glo4002.consulate.domain.Facts;
import ca.ulaval.glo4002.consulate.domain.NightLog;
import ca.ulaval.glo4002.consulate.domain.Species;
import ca.ulaval.glo4002.consulate.domain.dimensions.HomeDimension;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.Lane;
import ca.ulaval.glo4002.consulate.domain.files.FileNotFoundException;
import ca.ulaval.glo4002.consulate.domain.hearing.NoHearingHeldException;

import static ca.ulaval.glo4002.consulate.infrastructure.sqlite.ConsulateTestFixtures.createConsulateWithHistory;
import static ca.ulaval.glo4002.consulate.infrastructure.sqlite.ConsulateTestFixtures.describe;
import static ca.ulaval.glo4002.consulate.infrastructure.sqlite.ConsulateTestFixtures.lanes;
import static ca.ulaval.glo4002.consulate.infrastructure.sqlite.ConsulateTestFixtures.portal;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SQLiteConsulateTransactionTest {

    private static final String DATABASE_FILE_NAME = "consulate.db";
    private static final int FIRST_NIGHT = 1;
    private static final int THIRD_NIGHT = 3;
    private static final int A_MASS_KG = 75;
    private static final String STAYING_TRAVELLER = "EX-S1";
    private static final String UNKNOWN_TRAVELLER = "EX-UNKNOWN";
    private static final String ROLLBACK_FAILURE = "rollback failed";

    @TempDir
    private Path temporaryDirectory;

    @Test
    void givenFailingSaveAndFailingRollback_whenSaving_thenInitialFailureKeepsRollbackFailureAsSuppressed() {
        SQLiteConsulateRepository repository = new SQLiteConsulateRepository(connectionFactoryWithFailingRollback());
        Facts facts = new Facts();
        facts.addFact(new ArrivalFact(null, HomeDimension.SALARIA, A_MASS_KG, Species.QUIDAM));
        Consulate unsavableConsulate = new Consulate();
        unsavableConsulate.addNightLog(new NightLog(FIRST_NIGHT, facts));
        unsavableConsulate.executeHearing();

        IllegalStateException exception = assertThrows(IllegalStateException.class,
                () -> repository.save(unsavableConsulate));

        Throwable initialFailure = exception.getCause();
        assertAll(
                () -> assertTrue(initialFailure.getMessage().contains("NOT NULL"), initialFailure.getMessage()),
                () -> assertEquals(1, initialFailure.getSuppressed().length),
                () -> assertEquals(ROLLBACK_FAILURE, initialFailure.getSuppressed()[0].getMessage()));
    }

    @Test
    void givenSavedConsulate_whenSaveFails_thenPreviousStateIsKeptInDatabase() {
        SQLiteConsulateRepository repository = new SQLiteConsulateRepository(databasePath());
        repository.save(createConsulateWithHistory());
        List<String> savedState = describe(repository.getConsulate());
        Consulate unsavableConsulate = repository.getConsulate();
        Facts facts = new Facts();
        facts.addFact(new ArrivalFact(null, HomeDimension.SALARIA, A_MASS_KG, Species.QUIDAM));
        unsavableConsulate.addNightLog(new NightLog(THIRD_NIGHT, facts));
        unsavableConsulate.executeHearing();

        assertThrows(IllegalStateException.class, () -> repository.save(unsavableConsulate));

        assertEquals(savedState, describe(repository.getConsulate()));
        assertEquals(savedState, describe(new SQLiteConsulateRepository(databasePath()).getConsulate()));
    }

    @Test
    void givenFailingHearing_whenReadingAgainAndRestarting_thenNoPartialChangeIsVisible() {
        SQLiteConsulateRepository repository = new SQLiteConsulateRepository(databasePath());
        ConsulateService service = new ConsulateService(repository);
        service.submitRules(HomeDimension.SALARIA, lanes(portal(2, "100.00")));
        Facts facts = new Facts();
        facts.addFact(new ArrivalFact(STAYING_TRAVELLER, HomeDimension.SALARIA, A_MASS_KG, Species.QUIDAM));
        facts.addFact(new DepartureFact(UNKNOWN_TRAVELLER));
        service.addNightLog(new NightLog(FIRST_NIGHT, facts));
        List<String> stateBeforeHearing = describe(repository.getConsulate());

        assertThrows(FileNotFoundException.class, service::executeHearing);

        ConsulateService restartedService = new ConsulateService(new SQLiteConsulateRepository(databasePath()));
        assertAll(
                () -> assertEquals(stateBeforeHearing, describe(repository.getConsulate())),
                () -> assertEquals(new ConsulateStatus(0, FIRST_NIGHT, 0), service.getStatus()),
                () -> assertThrows(NoHearingHeldException.class, service::getLastHearingReport),
                () -> assertThrows(FileNotFoundException.class,
                        () -> service.getCurrentPassageFile(STAYING_TRAVELLER)),
                () -> assertTrue(service.getEffectiveRules()
                        .get(HomeDimension.SALARIA)
                        .values()
                        .stream()
                        .noneMatch(Lane::isOpen)),
                () -> assertEquals(stateBeforeHearing, describe(new SQLiteConsulateRepository(databasePath())
                        .getConsulate())),
                () -> assertEquals(new ConsulateStatus(0, FIRST_NIGHT, 0), restartedService.getStatus()));
    }

    private SQLiteConnectionFactory connectionFactoryWithFailingRollback() {
        return new SQLiteConnectionFactory(databasePath()) {

            @Override
            public Connection openConnection() {
                SQLiteConfig config = new SQLiteConfig();
                config.enforceForeignKeys(true);
                try {
                    return new ConnectionWithFailingRollback(databasePath(), config.toProperties());
                } catch (SQLException exception) {
                    throw new IllegalStateException(exception);
                }
            }
        };
    }

    private Path databasePath() {
        return temporaryDirectory.resolve(DATABASE_FILE_NAME);
    }

    private static class ConnectionWithFailingRollback extends JDBC4Connection {

        ConnectionWithFailingRollback(Path databasePath, Properties properties) throws SQLException {
            super("jdbc:sqlite:" + databasePath, databasePath.toString(), properties);
        }

        @Override
        public void rollback() throws SQLException {
            throw new SQLException(ROLLBACK_FAILURE);
        }
    }
}
