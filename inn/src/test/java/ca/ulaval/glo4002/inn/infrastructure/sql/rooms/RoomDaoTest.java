package ca.ulaval.glo4002.inn.infrastructure.sql.rooms;

import java.nio.file.Path;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import ca.ulaval.glo4002.inn.infrastructure.sqlite.SQLiteTestDatabase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RoomDaoTest {

    private static final RoomRow ROOM_3 = new RoomRow(3, "STANDARD", "NORMAL", "TEMPERATE", 2);
    private static final RoomRow ROOM_12 = new RoomRow(12, "HUMID", "LIGHT", "COLD", 4);

    @TempDir
    private Path temporaryDirectory;

    private RoomDao dao;

    @BeforeEach
    void setUp() {
        dao = new RoomDao(SQLiteTestDatabase.initializedExecutor(temporaryDirectory));
    }

    @Test
    void givenEmptyTable_whenFindAll_thenReturnsNoRows() {
        List<RoomRow> rows = dao.findAll();

        assertTrue(rows.isEmpty());
    }

    @Test
    void givenInsertedRooms_whenFindAll_thenReturnsThemAll() {
        dao.insertAll(List.of(ROOM_12, ROOM_3));

        List<RoomRow> rows = dao.findAll();

        assertEquals(Set.of(ROOM_12, ROOM_3), Set.copyOf(rows));
    }

    @Test
    void givenInsertedRooms_whenDeleteAll_thenFindAllReturnsNoRows() {
        dao.insertAll(List.of(ROOM_12, ROOM_3));

        dao.deleteAll();

        assertTrue(dao.findAll().isEmpty());
    }
}
