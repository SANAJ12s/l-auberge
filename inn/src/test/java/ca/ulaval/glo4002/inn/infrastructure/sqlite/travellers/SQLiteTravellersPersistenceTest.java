package ca.ulaval.glo4002.inn.infrastructure.sqlite.travellers;

import ca.ulaval.glo4002.inn.domain.travellers.*;
import ca.ulaval.glo4002.inn.domain.travellers.stays.Stays;
import ca.ulaval.glo4002.inn.infrastructure.sqlite.SQLiteConnectionFactory;
import ca.ulaval.glo4002.inn.infrastructure.sqlite.SQLiteDatabaseInitializer;
import ca.ulaval.glo4002.inn.infrastructure.sqlite.travellers.stays.SQLiteStaysPersistence;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class SQLiteTravellersPersistenceTest {

    private static final ExistanceNumber AN_EXISTANCE_NUMBER =
            new ExistanceNumber("6767");
    private static final TravellerName A_TRAVELLER_NAME =
            new TravellerName("John");
    private static final Species A_SPECIES = Species.values()[0];
    private static final TravellerMassKg A_MASS = new TravellerMassKg(70);
    private static final HomeDimension A_HOME_DIMENSION = HomeDimension.values()[0];

    private static final Traveller A_TRAVELLER = new Traveller(
            AN_EXISTANCE_NUMBER,
            A_TRAVELLER_NAME,
            A_SPECIES,
            A_MASS,
            A_HOME_DIMENSION,
            new Stays()
    );

    private SQLiteTravellersPersistence travellersPersistence;

    @Mock
    private SQLiteStaysPersistence staysPersistence;

    @TempDir
    Path temporaryDirectory;

    @BeforeEach
    void setUp() {
        travellersPersistence = createPersistence();
    }

    private Path databasePath() {
        return temporaryDirectory.resolve("inn.db");
    }

    private SQLiteTravellersPersistence createPersistence() {
        SQLiteConnectionFactory connectionFactory = new SQLiteConnectionFactory(databasePath());

        new SQLiteDatabaseInitializer(connectionFactory).initialize();

        return new SQLiteTravellersPersistence(connectionFactory, staysPersistence);
    }

    @Test
    void givenEmptyDatabase_whenLoad_thenReturnsEmptyTravellers() {
        Travellers travellers = travellersPersistence.load();

        assertTrue(travellers.isEmpty());
    }

    @Test
    void givenSavedTraveller_whenLoad_thenTravellerIsPresent() {
        Travellers travellers = new Travellers();
        travellers.put(AN_EXISTANCE_NUMBER, A_TRAVELLER);

        travellersPersistence.save(travellers);

        Travellers loadedTravellers = travellersPersistence.load();

        assertEquals(1, loadedTravellers.size());
        assertTrue(loadedTravellers.containsKey(AN_EXISTANCE_NUMBER));

        Traveller loadedTraveller = loadedTravellers.get(AN_EXISTANCE_NUMBER);

        assertEquals(AN_EXISTANCE_NUMBER, loadedTraveller.getExistanceNumber());
        assertEquals(A_TRAVELLER_NAME, loadedTraveller.getTravellerName());
        assertEquals(A_SPECIES, loadedTraveller.getSpecies());
        assertEquals(A_MASS, loadedTraveller.getTravellerMassKg());
        assertEquals(A_HOME_DIMENSION, loadedTraveller.getHomeDimension());
    }

    @Test
    void givenSavedTraveller_whenSave_thenSavesTravellerStays() {
        Travellers travellers = new Travellers();
        travellers.put(AN_EXISTANCE_NUMBER, A_TRAVELLER);

        travellersPersistence.save(travellers);

        verify(staysPersistence).save(
                A_TRAVELLER.getStays(),
                AN_EXISTANCE_NUMBER.existanceNumber()
        );
    }

    @Test
    void givenTravellerWithStays_whenLoad_thenLoadsTravellerStays() {
        Travellers travellers = new Travellers();
        travellers.put(AN_EXISTANCE_NUMBER, A_TRAVELLER);
        travellersPersistence.save(travellers);

        travellersPersistence.load();

        verify(staysPersistence).load(AN_EXISTANCE_NUMBER.existanceNumber());
    }
}