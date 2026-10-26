package ca.ulaval.glo4002.inn.infrastructure.sql.pantry;

import java.nio.file.Path;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import ca.ulaval.glo4002.inn.infrastructure.sqlite.SQLiteTestDatabase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FoodReserveDaoTest {

    private static final FoodReserveRow MEAT_RESERVE = new FoodReserveRow("MEAT", 30, 12, 0, 0);
    private static final FoodReserveRow MINERAL_RESERVE = new FoodReserveRow("MINERAL", 100, 50, 20, 10);

    @TempDir
    private Path temporaryDirectory;

    private FoodReserveDao dao;

    @BeforeEach
    void setUp() {
        dao = new FoodReserveDao(SQLiteTestDatabase.initializedExecutor(temporaryDirectory));
    }

    @Test
    void givenEmptyTable_whenFindAll_thenReturnsNoRows() {
        List<FoodReserveRow> rows = dao.findAll();

        assertTrue(rows.isEmpty());
    }

    @Test
    void givenInsertedReserves_whenFindAll_thenReturnsThemAll() {
        dao.insertAll(List.of(MINERAL_RESERVE, MEAT_RESERVE));

        List<FoodReserveRow> rows = dao.findAll();

        assertEquals(Set.of(MINERAL_RESERVE, MEAT_RESERVE), Set.copyOf(rows));
    }

    @Test
    void givenInsertedReserves_whenDeleteAll_thenFindAllReturnsNoRows() {
        dao.insertAll(List.of(MINERAL_RESERVE, MEAT_RESERVE));

        dao.deleteAll();

        assertTrue(dao.findAll().isEmpty());
    }
}
