package ca.ulaval.glo4002.inn.infrastructure.sqlite;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import ca.ulaval.glo4002.inn.domain.Inn;
import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.pantry.Subscription;
import ca.ulaval.glo4002.inn.domain.pantry.SubscriptionStatus;
import ca.ulaval.glo4002.inn.domain.staff.StaffingPolicy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SQLiteInnRepositoryTest {

    private static final int INITIAL_CURRENT_NIGHT = 0;
    private static final int NEXT_CURRENT_NIGHT = 1;
    private static final String DATABASE_FILE_NAME = "inn.db";
    private static final StaffingPolicy A_STAFFING_POLICY = StaffingPolicy.KITCHEN_FIRST;

    @TempDir
    private Path temporaryDirectory;

    @Test
    void givenNonexistentDatabase_whenRepositoryIsCreated_thenDatabaseFileIsCreated() {
        Path databasePath = databasePath();

        assertFalse(Files.exists(databasePath));

        new SQLiteInnRepository(databasePath);

        assertTrue(Files.exists(databasePath));
    }

    @Test
    void givenEmptyDatabase_whenGetInn_thenInitialCurrentNightIsZero() {
        SQLiteInnRepository repository = new SQLiteInnRepository(databasePath());

        Inn inn = repository.getInn();

        assertEquals(INITIAL_CURRENT_NIGHT, inn.getCurrentNight());
    }

    @Test
    void givenSavedCurrentNight_whenNewRepositoryIsCreated_thenCurrentNightIsStillPresent() {
        Path databasePath = databasePath();
        SQLiteInnRepository repository = new SQLiteInnRepository(databasePath);
        Inn inn = repository.getInn();
        inn.executeNight(A_STAFFING_POLICY);

        repository.save(inn);

        SQLiteInnRepository newRepository = new SQLiteInnRepository(databasePath);

        assertEquals(NEXT_CURRENT_NIGHT, newRepository.getInn().getCurrentNight());
    }

    @Test
    void givenSubscriptionSaved_whenRepositoryIsReloaded_thenSubscriptionIsRestored() {
        Path databasePath = temporaryDirectory.resolve("inn.db");
        SQLiteInnRepository repository = new SQLiteInnRepository(databasePath);
        Inn inn = repository.getInn();
        Subscription subscription = new Subscription("saucisson", FoodType.MEAT, 10, 3, 0);

        inn.getPantry().addSubscription(subscription);
        repository.save(inn);
        SQLiteInnRepository reloadedRepository = new SQLiteInnRepository(databasePath);

        Inn reloadedInn = reloadedRepository.getInn();
        List<Subscription> subscriptions = reloadedInn.getSubscriptions();

        assertEquals(1, subscriptions.size());
        assertEquals("saucisson", subscriptions.getFirst().getName());
        assertEquals(FoodType.MEAT, subscriptions.getFirst().getFoodType());
        assertEquals(SubscriptionStatus.ACTIVE, subscriptions.getFirst().getStatus());
        assertEquals(3, subscriptions.getFirst().getNextDeliveryNight());
    }

    private Path databasePath() {
        return temporaryDirectory.resolve(DATABASE_FILE_NAME);
    }
}
