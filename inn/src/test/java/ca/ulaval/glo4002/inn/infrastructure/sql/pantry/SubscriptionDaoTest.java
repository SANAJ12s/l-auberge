package ca.ulaval.glo4002.inn.infrastructure.sql.pantry;

import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import ca.ulaval.glo4002.inn.infrastructure.sqlite.SQLiteTestDatabase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SubscriptionDaoTest {

    private static final String A_NAME = "Verger";
    private static final String A_FOOD_TYPE = "PLANT";
    private static final SubscriptionRow AN_ACTIVE_SUBSCRIPTION = new SubscriptionRow(
            A_NAME, A_FOOD_TYPE, 5, 2, "ACTIVE", null, 7);
    private static final SubscriptionRow A_REFUSED_SUBSCRIPTION = new SubscriptionRow(
            A_NAME, A_FOOD_TYPE, 5, 2, "REFUSED", "SUBSCRIPTION_NAME_ALREADY_USED", null);
    private static final SubscriptionRow A_CANCELLED_SUBSCRIPTION = new SubscriptionRow(
            "Boucherie", "MEAT", 3, 4, "CANCELLED", null, null);

    @TempDir
    private Path temporaryDirectory;

    private SubscriptionDao dao;

    @BeforeEach
    void setUp() {
        dao = new SubscriptionDao(SQLiteTestDatabase.initializedExecutor(temporaryDirectory));
    }

    @Test
    void givenEmptyTable_whenFindAll_thenReturnsNoRows() {
        List<SubscriptionRow> rows = dao.findAll();

        assertTrue(rows.isEmpty());
    }

    @Test
    void givenInsertedSubscriptions_whenFindAll_thenReturnsThemInInsertionOrder() {
        dao.insertAll(List.of(AN_ACTIVE_SUBSCRIPTION, A_REFUSED_SUBSCRIPTION));

        List<SubscriptionRow> rows = dao.findAll();

        assertEquals(List.of(AN_ACTIVE_SUBSCRIPTION, A_REFUSED_SUBSCRIPTION), rows);
    }

    @Test
    void givenRowWithNullRefusalReasonAndNextDeliveryNight_whenFindAll_thenBothAreNull() {
        dao.insertAll(List.of(A_CANCELLED_SUBSCRIPTION));

        SubscriptionRow row = dao.findAll().getFirst();

        assertNull(row.refusalReason());
        assertNull(row.nextDeliveryNight());
    }

    @Test
    void givenInsertedSubscriptions_whenDeleteAll_thenFindAllReturnsNoRows() {
        dao.insertAll(List.of(AN_ACTIVE_SUBSCRIPTION, A_REFUSED_SUBSCRIPTION));

        dao.deleteAll();

        assertTrue(dao.findAll().isEmpty());
    }
}
