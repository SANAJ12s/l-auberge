package ca.ulaval.glo4002.inn.infrastructure.sqlite.rooms;

import ca.ulaval.glo4002.inn.domain.rooms.Room;
import ca.ulaval.glo4002.inn.domain.rooms.RoomCapacity;
import ca.ulaval.glo4002.inn.domain.rooms.RoomNumber;
import ca.ulaval.glo4002.inn.domain.rooms.Rooms;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Ambiance;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Atmosphere;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Gravity;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Temperature;
import ca.ulaval.glo4002.inn.domain.travellers.ExistanceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.Occupant;
import ca.ulaval.glo4002.inn.domain.travellers.TravellerName;
import ca.ulaval.glo4002.inn.infrastructure.sqlite.SQLiteConnectionFactory;
import ca.ulaval.glo4002.inn.infrastructure.sqlite.SQLiteDatabaseInitializer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SQLiteRoomsPersistenceTest {

    private static final ExistanceNumber AN_OCCUPANT_EXISTANCENUMBER = new ExistanceNumber("6767");
    private static final TravellerName AN_TRAVELLER_NAME = new TravellerName("John");
    private static final Occupant AN_OCCUPANT = new Occupant(AN_OCCUPANT_EXISTANCENUMBER, AN_TRAVELLER_NAME);

    private static final Room A_ROOM = new Room(
            new RoomNumber(1),
            new Ambiance(Atmosphere.STANDARD, Gravity.NORMAL, Temperature.TEMPERATE),
            new RoomCapacity(2),
            new ArrayList<>()
    );

    private static final Room A_ROOM_WITH_OCCUPANT = new Room(
            new RoomNumber(2),
            new Ambiance(Atmosphere.STANDARD, Gravity.NORMAL, Temperature.TEMPERATE),
            new RoomCapacity(2),
            new ArrayList<>(List.of(AN_OCCUPANT))
    );

    private SQLiteRoomsPersistence roomsSQL;

    @BeforeEach
    void setUp() {
        roomsSQL = createPersistence();
    }

    @TempDir
    Path temporaryDirectory;

    private Path databasePath() {
        return temporaryDirectory.resolve("inn.db");
    }

    private SQLiteRoomsPersistence createPersistence() {
        SQLiteConnectionFactory connectionFactory = new SQLiteConnectionFactory(databasePath());

        new SQLiteDatabaseInitializer(connectionFactory).initialize();

        return new SQLiteRoomsPersistence(connectionFactory);
    }

    @Test
    void givenEmptyDatabase_whenLoad_thenReturnsEmptyRooms() {
        Rooms rooms = roomsSQL.load();

        assertTrue(rooms.isEmpty());
    }

    @Test
    void givenSavedRoom_whenLoad_thenRoomIsPresent() {
        Rooms rooms = new Rooms();
        rooms.put(A_ROOM.getRoomNumber(), A_ROOM);

        roomsSQL.save(rooms);

        Rooms loadedRooms = roomsSQL.load();

        assertEquals(1, loadedRooms.size());
        assertTrue(loadedRooms.containsKey(A_ROOM.getRoomNumber()));
    }

    @Test
    void givenSavedRoomWithOccupant_whenLoad_thenOccupantIsPresent() {
        Rooms rooms = new Rooms();
        rooms.put(A_ROOM_WITH_OCCUPANT.getRoomNumber(), A_ROOM_WITH_OCCUPANT);

        roomsSQL.save(rooms);

        Room loadedRoom = roomsSQL.load().get(A_ROOM_WITH_OCCUPANT.getRoomNumber());

        assertEquals(1, loadedRoom.getOccupants().size());
        assertEquals(
                AN_OCCUPANT_EXISTANCENUMBER.existanceNumber(),
                loadedRoom.getOccupants().get(0).existanceNumber().existanceNumber()
        );
    }
}
