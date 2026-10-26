package ca.ulaval.glo4002.inn.infrastructure.sql.travellers;

import java.nio.file.Path;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import ca.ulaval.glo4002.inn.infrastructure.sqlite.SQLiteTestDatabase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TravellerDaoTest {

    private static final TravellerRow TRAVELLER_EX_1 = new TravellerRow("EX-1", "Alice", "QUIDAM", 70, "SALARIA");
    private static final TravellerRow TRAVELLER_EX_2 = new TravellerRow("EX-2", "Bob", "ONDIN", 55, "NIMBE");

    @TempDir
    private Path temporaryDirectory;

    private TravellerDao dao;

    @BeforeEach
    void setUp() {
        dao = new TravellerDao(SQLiteTestDatabase.initializedExecutor(temporaryDirectory));
    }

    @Test
    void givenEmptyTable_whenFindAll_thenReturnsNoRows() {
        List<TravellerRow> rows = dao.findAll();

        assertTrue(rows.isEmpty());
    }

    @Test
    void givenInsertedTravellers_whenFindAll_thenReturnsThemAll() {
        dao.insertAll(List.of(TRAVELLER_EX_2, TRAVELLER_EX_1));

        List<TravellerRow> rows = dao.findAll();

        assertEquals(Set.of(TRAVELLER_EX_1, TRAVELLER_EX_2), Set.copyOf(rows));
    }

    @Test
    void givenInsertedTravellers_whenDeleteAll_thenFindAllReturnsNoRows() {
        dao.insertAll(List.of(TRAVELLER_EX_2, TRAVELLER_EX_1));

        dao.deleteAll();

        assertTrue(dao.findAll().isEmpty());
    }
}
