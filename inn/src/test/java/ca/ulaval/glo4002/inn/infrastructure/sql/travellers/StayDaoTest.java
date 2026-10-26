package ca.ulaval.glo4002.inn.infrastructure.sql.travellers;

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

class StayDaoTest {

    private static final String A_TRAVELLER_EXISTANCE_NUMBER = "EX-1";
    private static final TravellerRow THE_TRAVELLER = new TravellerRow(A_TRAVELLER_EXISTANCE_NUMBER, "Alice", "QUIDAM",
            70, "SALARIA");
    private static final StayRow AN_ACTIVE_STAY = new StayRow(
            A_TRAVELLER_EXISTANCE_NUMBER, "ACTIVE", 1, "ROYAL", 3, 7, 2, 4, null, 450f);
    private static final StayRow A_REFUSED_STAY = new StayRow(
            A_TRAVELLER_EXISTANCE_NUMBER, "REFUSED", 5, "MODEST", 2, null, null, null, "NO_COMPATIBLE_ROOM", 0f);

    @TempDir
    private Path temporaryDirectory;

    private StayDao dao;

    @BeforeEach
    void setUp() {
        SqlStatementExecutor executor = SQLiteTestDatabase.initializedExecutor(temporaryDirectory);
        new TravellerDao(executor).insertAll(List.of(THE_TRAVELLER));
        dao = new StayDao(executor);
    }

    @Test
    void givenEmptyTable_whenFindAll_thenReturnsNoRows() {
        List<StayRow> rows = dao.findAll();

        assertTrue(rows.isEmpty());
    }

    @Test
    void givenInsertedStays_whenFindAll_thenReturnsThemInInsertionOrder() {
        dao.insertAll(List.of(AN_ACTIVE_STAY, A_REFUSED_STAY));

        List<StayRow> rows = dao.findAll();

        assertEquals(List.of(AN_ACTIVE_STAY, A_REFUSED_STAY), rows);
    }

    @Test
    void givenRefusedStayRow_whenFindAll_thenRoomNumberFirstNightAndLastNightAreNull() {
        dao.insertAll(List.of(A_REFUSED_STAY));

        StayRow row = dao.findAll().getFirst();

        assertNull(row.roomNumber());
        assertNull(row.firstNight());
        assertNull(row.lastNight());
    }

    @Test
    void givenInsertedStays_whenDeleteAll_thenFindAllReturnsNoRows() {
        dao.insertAll(List.of(AN_ACTIVE_STAY, A_REFUSED_STAY));

        dao.deleteAll();

        assertTrue(dao.findAll().isEmpty());
    }
}
