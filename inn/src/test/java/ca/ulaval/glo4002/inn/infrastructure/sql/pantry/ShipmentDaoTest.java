package ca.ulaval.glo4002.inn.infrastructure.sql.pantry;

import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import ca.ulaval.glo4002.inn.infrastructure.sql.SqlStatementExecutor;
import ca.ulaval.glo4002.inn.infrastructure.sqlite.SQLiteTestDatabase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShipmentDaoTest {

    private static final String A_FOOD_TYPE = "PLANT";
    private static final FoodReserveRow THE_RESERVE = new FoodReserveRow(A_FOOD_TYPE, 40, 0, 0, 0);
    private static final ShipmentRow A_DISCARDED_SHIPMENT = new ShipmentRow(A_FOOD_TYPE, 12, 1, 4);
    private static final ShipmentRow A_STOCKED_SHIPMENT = new ShipmentRow(A_FOOD_TYPE, 10, 3, null);

    @TempDir
    private Path temporaryDirectory;

    private ShipmentDao dao;

    @BeforeEach
    void setUp() {
        SqlStatementExecutor executor = SQLiteTestDatabase.initializedExecutor(temporaryDirectory);
        new FoodReserveDao(executor).insertAll(List.of(THE_RESERVE));
        dao = new ShipmentDao(executor);
    }

    @Test
    void givenEmptyTable_whenFindAll_thenReturnsNoRows() {
        List<ShipmentRow> rows = dao.findAll();

        assertTrue(rows.isEmpty());
    }

    @Test
    void givenInsertedShipments_whenFindAll_thenReturnsThemInInsertionOrder() {
        dao.insertAll(List.of(A_DISCARDED_SHIPMENT, A_STOCKED_SHIPMENT));

        List<ShipmentRow> rows = dao.findAll();

        assertEquals(List.of(A_DISCARDED_SHIPMENT, A_STOCKED_SHIPMENT), rows);
    }

    @Test
    void givenRowWithNullDiscardedAtNight_whenFindAll_thenDiscardedAtNightIsNull() {
        dao.insertAll(List.of(A_STOCKED_SHIPMENT));

        List<ShipmentRow> rows = dao.findAll();

        assertNull(rows.getFirst().discardedAtNight());
    }

    @Test
    void givenInsertedShipments_whenDeleteAll_thenFindAllReturnsNoRows() {
        dao.insertAll(List.of(A_DISCARDED_SHIPMENT, A_STOCKED_SHIPMENT));

        dao.deleteAll();

        assertTrue(dao.findAll().isEmpty());
    }
}
