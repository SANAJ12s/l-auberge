package ca.ulaval.glo4002.inn.infrastructure.sql.pantry;

import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import ca.ulaval.glo4002.inn.infrastructure.sqlite.SQLiteTestDatabase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProcessedOrderDaoTest {

    private static final ProcessedOrderRow AN_ORDER = new ProcessedOrderRow("PLANT", 12, 3, 5);
    private static final ProcessedOrderRow ANOTHER_ORDER = new ProcessedOrderRow("MEAT", 5, 3, 4);

    @TempDir
    private Path temporaryDirectory;

    private ProcessedOrderDao dao;

    @BeforeEach
    void setUp() {
        dao = new ProcessedOrderDao(SQLiteTestDatabase.initializedExecutor(temporaryDirectory));
    }

    @Test
    void givenEmptyTable_whenFindAll_thenReturnsNoRows() {
        List<ProcessedOrderRow> rows = dao.findAll();

        assertTrue(rows.isEmpty());
    }

    @Test
    void givenInsertedOrders_whenFindAll_thenReturnsThemInInsertionOrder() {
        dao.insertAll(List.of(AN_ORDER, ANOTHER_ORDER));

        List<ProcessedOrderRow> rows = dao.findAll();

        assertEquals(List.of(AN_ORDER, ANOTHER_ORDER), rows);
    }

    @Test
    void givenInsertedOrders_whenDeleteAll_thenFindAllReturnsNoRows() {
        dao.insertAll(List.of(AN_ORDER, ANOTHER_ORDER));

        dao.deleteAll();

        assertTrue(dao.findAll().isEmpty());
    }
}
