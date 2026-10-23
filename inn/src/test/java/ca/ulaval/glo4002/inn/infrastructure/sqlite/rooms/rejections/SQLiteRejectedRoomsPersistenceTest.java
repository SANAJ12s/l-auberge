package ca.ulaval.glo4002.inn.infrastructure.sqlite.rooms.rejections;

import ca.ulaval.glo4002.inn.domain.rooms.RoomNumber;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.Operation;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.Reason;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.RejectedRoom;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.RejectedRooms;
import ca.ulaval.glo4002.inn.infrastructure.sqlite.SQLiteConnectionFactory;
import ca.ulaval.glo4002.inn.infrastructure.sqlite.SQLiteDatabaseInitializer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SQLiteRejectedRoomsPersistenceTest {

    private static final RoomNumber A_ROOM_NUMBER = new RoomNumber(1);
    private static final Operation AN_OPERATION = Operation.RECONFIGURE;
    private static final Reason A_REASON = Reason.ROOM_NOT_FOUND;
    private static final int A_REJECTED_NIGHT = 3;

    private static final RejectedRoom A_REJECTED_ROOM = new RejectedRoom(
            A_ROOM_NUMBER,
            AN_OPERATION,
            A_REASON,
            A_REJECTED_NIGHT
    );

    private SQLiteRejectedRoomsPersistence rejectedRoomsPersistence;

    @TempDir
    Path temporaryDirectory;

    @BeforeEach
    void setUp() {
        rejectedRoomsPersistence = createPersistence();
    }

    private Path databasePath() {
        return temporaryDirectory.resolve("inn.db");
    }

    private SQLiteRejectedRoomsPersistence createPersistence() {
        SQLiteConnectionFactory connectionFactory = new SQLiteConnectionFactory(databasePath());

        new SQLiteDatabaseInitializer(connectionFactory).initialize();

        return new SQLiteRejectedRoomsPersistence(connectionFactory);
    }

    @Test
    void givenEmptyDatabase_whenLoad_thenReturnsEmptyRejectedRooms() {
        RejectedRooms rejectedRooms = rejectedRoomsPersistence.load();

        assertTrue(rejectedRooms.isEmpty());
    }

    @Test
    void givenSavedRejectedRoom_whenLoad_thenRejectedRoomIsPresent() {
        RejectedRooms rejectedRooms = new RejectedRooms();
        rejectedRooms.add(A_REJECTED_ROOM);

        rejectedRoomsPersistence.save(rejectedRooms);

        RejectedRooms loadedRejectedRooms = rejectedRoomsPersistence.load();

        assertEquals(1, loadedRejectedRooms.size());

        RejectedRoom loadedRoom = loadedRejectedRooms.iterator().next();

        assertEquals(A_ROOM_NUMBER, loadedRoom.roomNumber());
        assertEquals(AN_OPERATION, loadedRoom.operation());
        assertEquals(A_REASON, loadedRoom.reason());
        assertEquals(A_REJECTED_NIGHT, loadedRoom.rejectedNight());
    }
}