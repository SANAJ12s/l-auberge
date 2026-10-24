package ca.ulaval.glo4002.inn.infrastructure.sqlite.pantry;

import java.nio.file.Path;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import ca.ulaval.glo4002.inn.domain.pantry.Pantry;
import ca.ulaval.glo4002.inn.infrastructure.sqlite.SQLiteConnectionFactory;
import ca.ulaval.glo4002.inn.infrastructure.sqlite.SQLiteDatabaseInitializer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SQLitePantryPersistenceTest {

    private static final Pantry A_PANTRY = new Pantry();

    @TempDir
    Path temporaryDirectory;

    private SQLitePantryPersistence pantryPersistence;

    @BeforeEach
    void setUp() {
        pantryPersistence = createPersistence();
    }

    private Path databasePath() {
        return temporaryDirectory.resolve("inn.db");
    }

    private SQLitePantryPersistence createPersistence() {
        SQLiteConnectionFactory connectionFactory = new SQLiteConnectionFactory(databasePath());

        new SQLiteDatabaseInitializer(connectionFactory).initialize();

        return new SQLitePantryPersistence(connectionFactory);
    }

    @Test
    void givenEmptyDatabase_whenLoad_thenReturnsDefaultPantry() {
        Pantry pantry = pantryPersistence.load();

        assertFalse(pantry.getFoodReserves().isEmpty());
        assertTrue(pantry.getOrders().isEmpty());
        assertTrue(pantry.getSubscriptions().isEmpty());
    }

    @Test
    void givenSavedPantry_whenLoad_thenPantryIsPresent() {
        pantryPersistence.save(A_PANTRY);

        Pantry loadedPantry = pantryPersistence.load();

        assertEquals(A_PANTRY.getFoodReserves().size(), loadedPantry.getFoodReserves().size());
        assertEquals(A_PANTRY.getOrders().size(), loadedPantry.getOrders().size());
        assertEquals(A_PANTRY.getSubscriptions().size(), loadedPantry.getSubscriptions().size());
    }
}
