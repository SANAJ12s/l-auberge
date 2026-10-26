package ca.ulaval.glo4002.inn.infrastructure.sql.rooms;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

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

import static org.junit.jupiter.api.Assertions.assertEquals;

class RoomsPersistenceMapperTest {

    private static final RoomNumber ROOM_NUMBER_12 = new RoomNumber(12);
    private static final RoomNumber ROOM_NUMBER_3 = new RoomNumber(3);
    private static final Ambiance ROOM_12_AMBIANCE = new Ambiance(Atmosphere.STANDARD, Gravity.NORMAL,
            Temperature.TEMPERATE);
    private static final Ambiance ROOM_3_AMBIANCE = new Ambiance(Atmosphere.HUMID, Gravity.LIGHT, Temperature.COLD);
    private static final RoomCapacity ROOM_12_CAPACITY = new RoomCapacity(2);
    private static final RoomCapacity ROOM_3_CAPACITY = new RoomCapacity(1);
    private static final RoomRow ROOM_12_ROW = new RoomRow(12, "STANDARD", "NORMAL", "TEMPERATE", 2);
    private static final RoomRow ROOM_3_ROW = new RoomRow(3, "HUMID", "LIGHT", "COLD", 1);
    private static final String AN_EXISTANCE_NUMBER = "EX-123";
    private static final String A_TRAVELLER_NAME = "Alice";
    private static final String ANOTHER_EXISTANCE_NUMBER = "EX-456";
    private static final String ANOTHER_TRAVELLER_NAME = "Bob";
    private static final String A_THIRD_EXISTANCE_NUMBER = "EX-789";
    private static final String A_THIRD_TRAVELLER_NAME = "Carol";
    private static final Occupant AN_OCCUPANT_OF_ROOM_12 = new Occupant(
            new ExistanceNumber(AN_EXISTANCE_NUMBER), new TravellerName(A_TRAVELLER_NAME));
    private static final Occupant ANOTHER_OCCUPANT_OF_ROOM_12 = new Occupant(
            new ExistanceNumber(ANOTHER_EXISTANCE_NUMBER), new TravellerName(ANOTHER_TRAVELLER_NAME));
    private static final Occupant AN_OCCUPANT_OF_ROOM_3 = new Occupant(
            new ExistanceNumber(A_THIRD_EXISTANCE_NUMBER), new TravellerName(A_THIRD_TRAVELLER_NAME));
    private static final OccupantRow AN_OCCUPANT_ROW_OF_ROOM_12 = new OccupantRow(12, AN_EXISTANCE_NUMBER,
            A_TRAVELLER_NAME);
    private static final OccupantRow ANOTHER_OCCUPANT_ROW_OF_ROOM_12 = new OccupantRow(12, ANOTHER_EXISTANCE_NUMBER,
            ANOTHER_TRAVELLER_NAME);
    private static final OccupantRow AN_OCCUPANT_ROW_OF_ROOM_3 = new OccupantRow(3, A_THIRD_EXISTANCE_NUMBER,
            A_THIRD_TRAVELLER_NAME);

    private RoomsPersistenceMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new RoomsPersistenceMapper();
    }

    @Test
    void givenRoomRows_whenToDomain_thenEachRoomHasItsNumberAmbianceAndCapacity() {
        Rooms rooms = mapper.toDomain(List.of(ROOM_12_ROW, ROOM_3_ROW), List.of());

        Room room = rooms.get(ROOM_NUMBER_12);
        assertEquals(Set.of(ROOM_NUMBER_12, ROOM_NUMBER_3), rooms.keySet());
        assertEquals(ROOM_12_AMBIANCE, room.getAmbiance());
        assertEquals(ROOM_12_CAPACITY, room.getRoomCapacity());
    }

    @Test
    void givenOccupantRowsOfTwoRooms_whenToDomain_thenEachRoomGetsOnlyItsOccupantsInOrder() {
        List<OccupantRow> occupantRows = List.of(AN_OCCUPANT_ROW_OF_ROOM_12, AN_OCCUPANT_ROW_OF_ROOM_3,
                ANOTHER_OCCUPANT_ROW_OF_ROOM_12);

        Rooms rooms = mapper.toDomain(List.of(ROOM_12_ROW, ROOM_3_ROW), occupantRows);

        assertEquals(List.of(AN_OCCUPANT_OF_ROOM_12, ANOTHER_OCCUPANT_OF_ROOM_12),
                rooms.get(ROOM_NUMBER_12).getOccupants());
        assertEquals(List.of(AN_OCCUPANT_OF_ROOM_3), rooms.get(ROOM_NUMBER_3).getOccupants());
    }

    @Test
    void givenRooms_whenToRoomRows_thenReturnsOneRowPerRoom() {
        Rooms rooms = new Rooms();
        rooms.configure(new Room(ROOM_NUMBER_12, ROOM_12_AMBIANCE, ROOM_12_CAPACITY));
        rooms.configure(new Room(ROOM_NUMBER_3, ROOM_3_AMBIANCE, ROOM_3_CAPACITY));

        List<RoomRow> rows = mapper.toRoomRows(rooms);

        assertEquals(Set.of(ROOM_12_ROW, ROOM_3_ROW), Set.copyOf(rows));
    }

    @Test
    void givenRoomsWithOccupants_whenToOccupantRows_thenReturnsOneRowPerOccupantWithItsRoomNumber() {
        Room room12 = new Room(ROOM_NUMBER_12, ROOM_12_AMBIANCE, ROOM_12_CAPACITY);
        room12.addOccupant(AN_OCCUPANT_OF_ROOM_12);
        room12.addOccupant(ANOTHER_OCCUPANT_OF_ROOM_12);
        Room room3 = new Room(ROOM_NUMBER_3, ROOM_3_AMBIANCE, ROOM_3_CAPACITY);
        room3.addOccupant(AN_OCCUPANT_OF_ROOM_3);
        Rooms rooms = new Rooms();
        rooms.configure(room12);
        rooms.configure(room3);

        List<OccupantRow> rows = mapper.toOccupantRows(rooms);

        assertEquals(Set.of(AN_OCCUPANT_ROW_OF_ROOM_12, ANOTHER_OCCUPANT_ROW_OF_ROOM_12, AN_OCCUPANT_ROW_OF_ROOM_3),
                Set.copyOf(rows));
    }
}
