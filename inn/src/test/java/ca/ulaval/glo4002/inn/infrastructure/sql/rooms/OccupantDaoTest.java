package ca.ulaval.glo4002.inn.infrastructure.sql.rooms;

import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import ca.ulaval.glo4002.inn.infrastructure.sql.SqlStatementExecutor;
import ca.ulaval.glo4002.inn.infrastructure.sqlite.SQLiteTestDatabase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OccupantDaoTest {

    private static final int A_ROOM_NUMBER = 7;
    private static final RoomRow THE_ROOM = new RoomRow(A_ROOM_NUMBER, "STANDARD", "NORMAL", "TEMPERATE", 2);
    private static final OccupantRow AN_OCCUPANT = new OccupantRow(A_ROOM_NUMBER, "EX-123", "Alice");
    private static final OccupantRow ANOTHER_OCCUPANT_OF_THE_SAME_ROOM = new OccupantRow(A_ROOM_NUMBER, "EX-456",
            "Bob");

    @TempDir
    private Path temporaryDirectory;

    private OccupantDao dao;

    @BeforeEach
    void setUp() {
        SqlStatementExecutor executor = SQLiteTestDatabase.initializedExecutor(temporaryDirectory);
        new RoomDao(executor).insertAll(List.of(THE_ROOM));
        dao = new OccupantDao(executor);
    }

    @Test
    void givenEmptyTable_whenFindAll_thenReturnsNoRows() {
        List<OccupantRow> rows = dao.findAll();

        assertTrue(rows.isEmpty());
    }

    @Test
    void givenInsertedOccupants_whenFindAll_thenReturnsThemInInsertionOrder() {
        dao.insertAll(List.of(AN_OCCUPANT, ANOTHER_OCCUPANT_OF_THE_SAME_ROOM));

        List<OccupantRow> rows = dao.findAll();

        assertEquals(List.of(AN_OCCUPANT, ANOTHER_OCCUPANT_OF_THE_SAME_ROOM), rows);
    }

    @Test
    void givenInsertedOccupants_whenDeleteAll_thenFindAllReturnsNoRows() {
        dao.insertAll(List.of(AN_OCCUPANT, ANOTHER_OCCUPANT_OF_THE_SAME_ROOM));

        dao.deleteAll();

        assertTrue(dao.findAll().isEmpty());
    }
}
