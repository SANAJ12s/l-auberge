package ca.ulaval.glo4002.consulate.infrastructure.sqlite;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import ca.ulaval.glo4002.consulate.domain.ArrivalFact;
import ca.ulaval.glo4002.consulate.domain.Consulate;
import ca.ulaval.glo4002.consulate.domain.ConsulateRepository;
import ca.ulaval.glo4002.consulate.domain.ConsulateRepositoryTest;
import ca.ulaval.glo4002.consulate.domain.Species;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneEntryType;
import ca.ulaval.glo4002.consulate.domain.files.PassageFile;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

class SQLiteConsulateRepositoryTest extends ConsulateRepositoryTest {

    private static final String DATABASE_FILE_NAME = "consulate.db";
    private static final String[] STORED_SPECIES = {"QUIDAM", "PYROPHORE", "PLANTAGENET", "MERFOLK", "MENHIR"};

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

    @Test
    void givenSpeciesStoredAsEnumNames_whenLoadingConsulate_thenEachSpeciesAndItsLaneAreRestored()
            throws SQLException {
        insertRowsWithEveryStoredSpecies();

        Consulate consulate = reopenConsulateRepository().getConsulate();

        assertThat(consulate.getPassageFiles())
                .extracting(PassageFile::getSpecies, PassageFile::getLaneEntryType)
                .containsExactlyInAnyOrder(
                        tuple(Species.QUIDAM, LaneEntryType.PORTAL),
                        tuple(Species.PYROPHORE, LaneEntryType.PORTAL),
                        tuple(Species.PLANTAGENET, LaneEntryType.CURRENT),
                        tuple(Species.MERFOLK, LaneEntryType.CURRENT),
                        tuple(Species.MENHIR, LaneEntryType.CONVOY));
        assertThat(arrivalFactsOf(consulate))
                .extracting(ArrivalFact::getSpecies)
                .containsExactly(Species.QUIDAM, Species.PYROPHORE, Species.PLANTAGENET, Species.MERFOLK,
                        Species.MENHIR);
    }

    private void insertRowsWithEveryStoredSpecies() throws SQLException {
        SQLiteConnectionFactory connectionFactory = new SQLiteConnectionFactory(
                temporaryDirectory.resolve(DATABASE_FILE_NAME));
        try (Connection connection = connectionFactory.openConnection();
                Statement statement = connection.createStatement()) {
            statement.executeUpdate("""
                    INSERT INTO consulate (id, current_hearing, last_received_night, last_read_night)
                    VALUES (1, 1, 1, 1)
                    """);
            statement.executeUpdate("INSERT INTO night_log (position, night) VALUES (0, 1)");
            for (int position = 0; position < STORED_SPECIES.length; position++) {
                String species = STORED_SPECIES[position];
                statement.executeUpdate("""
                        INSERT INTO night_fact (night, position, type, existence_number, dimension, mass_kg, species)
                        VALUES (1, %d, 'TRAVELLER_ADMITTED', 'EX-%s', 'SALARIA', 70, '%s')
                        """.formatted(position, species, species));
                statement.executeUpdate("""
                        INSERT INTO passage_file (existence_number, visit, dimension, mass_kg, species,
                                opened_at_hearing, status)
                        VALUES ('EX-%s', 1, 'SALARIA', 70, '%s', 1, 'IN_STAY')
                        """.formatted(species, species));
            }
        }
    }

    private List<ArrivalFact> arrivalFactsOf(Consulate consulate) {
        return consulate.getNightLogs()
                .stream()
                .flatMap(nightLog -> nightLog.getFacts().stream())
                .map(ArrivalFact.class::cast)
                .toList();
    }
}
