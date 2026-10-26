package ca.ulaval.glo4002.inn.infrastructure.sql.rooms.rejections;

import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import ca.ulaval.glo4002.inn.infrastructure.sqlite.SQLiteTestDatabase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RejectedRoomDaoTest {

    private static final RejectedRoomRow A_ROW = new RejectedRoomRow(7, "SETUP", "ROOM_NUMBER_ALREADY_USED", 3);
    private static final RejectedRoomRow A_ROW_FOR_THE_SAME_ROOM_ANOTHER_NIGHT = new RejectedRoomRow(7, "RECONFIGURE",
            "ROOM_NOT_EMPTY", 5);

    @TempDir
    private Path temporaryDirectory;

    private RejectedRoomDao dao;

    @BeforeEach
    void setUp() {
        dao = new RejectedRoomDao(SQLiteTestDatabase.initializedExecutor(temporaryDirectory));
    }

    @Test
    void givenEmptyTable_whenFindAll_thenReturnsNoRows() {
        List<RejectedRoomRow> rows = dao.findAll();

        assertTrue(rows.isEmpty());
    }

    @Test
    void givenInsertedRows_whenFindAll_thenReturnsThemInInsertionOrder() {
        dao.insertAll(List.of(A_ROW, A_ROW_FOR_THE_SAME_ROOM_ANOTHER_NIGHT));

        List<RejectedRoomRow> rows = dao.findAll();

        assertEquals(List.of(A_ROW, A_ROW_FOR_THE_SAME_ROOM_ANOTHER_NIGHT), rows);
    }

    @Test
    void givenInsertedRows_whenDeleteAll_thenFindAllReturnsNoRows() {
        dao.insertAll(List.of(A_ROW, A_ROW_FOR_THE_SAME_ROOM_ANOTHER_NIGHT));

        dao.deleteAll();

        assertTrue(dao.findAll().isEmpty());
    }
}
