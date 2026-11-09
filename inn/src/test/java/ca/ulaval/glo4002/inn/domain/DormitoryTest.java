package ca.ulaval.glo4002.inn.domain;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.inn.domain.rooms.Room;
import ca.ulaval.glo4002.inn.domain.rooms.RoomNumber;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.Operation;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.Reason;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.RejectedRoom;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Ambiance;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Atmosphere;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Gravity;
import ca.ulaval.glo4002.inn.domain.rooms.settings.RoomPackage;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Status;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Temperature;
import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.HomeDimension;
import ca.ulaval.glo4002.inn.domain.travellers.Species;
import ca.ulaval.glo4002.inn.domain.travellers.Traveller;
import ca.ulaval.glo4002.inn.domain.travellers.stays.RefusalReason;
import ca.ulaval.glo4002.inn.domain.travellers.stays.Stay;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DormitoryTest {

    private static final int A_NIGHT = 3;
    private static final RoomNumber A_ROOM_NUMBER = new RoomNumber(1);
    private static final RoomNumber AN_UNKNOWN_ROOM_NUMBER = new RoomNumber(9);
    private static final Species A_SPECIES = Species.QUIDAM;
    private static final Ambiance AN_AMBIANCE_FOR_THE_SPECIES = A_SPECIES.getSuitableAmbiance();
    private static final Ambiance ANOTHER_AMBIANCE = new Ambiance(Atmosphere.HUMID, Gravity.LIGHT, Temperature.COLD);
    private static final int A_CAPACITY = 2;
    private static final int AN_INVALID_CAPACITY = 0;
    private static final RoomPackage A_ROOM_PACKAGE = RoomPackage.COMFORT;
    private static final int A_NUMBER_OF_NIGHTS = 3;

    private Dormitory dormitory;
    private Room room;
    private Traveller traveller;

    @BeforeEach
    void setUp() {
        dormitory = new Dormitory();
        room = new Room(A_ROOM_NUMBER, AN_AMBIANCE_FOR_THE_SPECIES, A_CAPACITY);
        traveller = new Traveller(new ExistenceNumber("EX-4417-Q"), "Aliqua", A_SPECIES, 100, HomeDimension.SALARIA);
    }

    @Test
    void givenInvalidRoom_whenConfiguringARoom_thenRoomIsNeitherKeptNorRejected() {
        Room invalidRoom = new Room(A_ROOM_NUMBER, AN_AMBIANCE_FOR_THE_SPECIES, AN_INVALID_CAPACITY);

        dormitory.configureARoom(A_NIGHT, invalidRoom);

        assertTrue(dormitory.getRooms().getAllRooms().isEmpty());
        assertTrue(dormitory.getRejectedRooms().getAllRejectedRooms().isEmpty());
    }

    @Test
    void whenConfiguringARoom_thenRoomIsAvailable() {
        dormitory.configureARoom(A_NIGHT, room);

        assertSame(room, dormitory.getRooms().getRoomByRoomNumber(A_ROOM_NUMBER));
    }

    @Test
    void givenRoomNumberAlreadyUsed_whenConfiguringARoom_thenSetupIsRejected() {
        dormitory.configureARoom(A_NIGHT, room);
        Room roomWithSameNumber = new Room(A_ROOM_NUMBER, ANOTHER_AMBIANCE, A_CAPACITY);

        dormitory.configureARoom(A_NIGHT, roomWithSameNumber);

        RejectedRoom expectedRejection = new RejectedRoom(A_ROOM_NUMBER, Operation.SETUP,
                Reason.ROOM_NUMBER_ALREADY_USED, A_NIGHT);
        assertEquals(List.of(expectedRejection), dormitory.getRejectedRooms().getAllRejectedRooms());
    }

    @Test
    void givenRoomNumberAlreadyUsed_whenConfiguringARoom_thenExistingRoomIsKept() {
        dormitory.configureARoom(A_NIGHT, room);
        Room roomWithSameNumber = new Room(A_ROOM_NUMBER, ANOTHER_AMBIANCE, A_CAPACITY);

        dormitory.configureARoom(A_NIGHT, roomWithSameNumber);

        assertSame(room, dormitory.getRooms().getRoomByRoomNumber(A_ROOM_NUMBER));
    }

    @Test
    void givenInvalidSettings_whenReconfiguringARoom_thenRoomIsNeitherChangedNorRejected() {
        dormitory.configureARoom(A_NIGHT, room);
        Room invalidSettings = new Room(A_ROOM_NUMBER, ANOTHER_AMBIANCE, AN_INVALID_CAPACITY);

        dormitory.reconfigureARoom(A_NIGHT, invalidSettings);

        assertSame(room, dormitory.getRooms().getRoomByRoomNumber(A_ROOM_NUMBER));
        assertTrue(dormitory.getRejectedRooms().getAllRejectedRooms().isEmpty());
    }

    @Test
    void givenEmptyRoom_whenReconfiguringARoom_thenRoomTakesTheNewSettings() {
        dormitory.configureARoom(A_NIGHT, room);
        Room newSettings = new Room(A_ROOM_NUMBER, ANOTHER_AMBIANCE, A_CAPACITY);

        dormitory.reconfigureARoom(A_NIGHT, newSettings);

        assertSame(newSettings, dormitory.getRooms().getRoomByRoomNumber(A_ROOM_NUMBER));
    }

    @Test
    void givenUnknownRoom_whenReconfiguringARoom_thenRejectedForRoomNotFound() {
        Room unknownRoom = new Room(AN_UNKNOWN_ROOM_NUMBER, ANOTHER_AMBIANCE, A_CAPACITY);

        dormitory.reconfigureARoom(A_NIGHT, unknownRoom);

        RejectedRoom expectedRejection = new RejectedRoom(AN_UNKNOWN_ROOM_NUMBER, Operation.RECONFIGURE,
                Reason.ROOM_NOT_FOUND, A_NIGHT);
        assertEquals(List.of(expectedRejection), dormitory.getRejectedRooms().getAllRejectedRooms());
    }

    @Test
    void givenOccupiedRoom_whenReconfiguringARoom_thenRejectedForRoomNotEmpty() {
        dormitory.configureARoom(A_NIGHT, room);
        dormitory.requestAStay(A_NIGHT, traveller, A_ROOM_PACKAGE, A_NUMBER_OF_NIGHTS);
        Room newSettings = new Room(A_ROOM_NUMBER, ANOTHER_AMBIANCE, A_CAPACITY);

        dormitory.reconfigureARoom(A_NIGHT, newSettings);

        RejectedRoom expectedRejection = new RejectedRoom(A_ROOM_NUMBER, Operation.RECONFIGURE,
                Reason.ROOM_NOT_EMPTY, A_NIGHT);
        assertEquals(List.of(expectedRejection), dormitory.getRejectedRooms().getAllRejectedRooms());
    }

    @Test
    void whenRequestingAStay_thenStayIsReservedAtTheCurrentNight() {
        dormitory.configureARoom(A_NIGHT, room);

        dormitory.requestAStay(A_NIGHT, traveller, A_ROOM_PACKAGE, A_NUMBER_OF_NIGHTS);

        assertEquals(A_NIGHT, theStay().getReservedAtNight());
    }

    @Test
    void givenSuitableRoom_whenRequestingAStay_thenStayIsBookedInThatRoom() {
        dormitory.configureARoom(A_NIGHT, room);

        dormitory.requestAStay(A_NIGHT, traveller, A_ROOM_PACKAGE, A_NUMBER_OF_NIGHTS);

        assertEquals(Status.BOOKED, theStay().getStatus());
        assertEquals(A_ROOM_NUMBER, theStay().getRoomNumber());
    }

    @Test
    void givenSuitableRoom_whenRequestingAStay_thenPlaceIsRetainedInTheRoom() {
        dormitory.configureARoom(A_NIGHT, room);

        dormitory.requestAStay(A_NIGHT, traveller, A_ROOM_PACKAGE, A_NUMBER_OF_NIGHTS);

        assertEquals(A_CAPACITY - 1, room.getRoomFreeSpaces());
    }

    @Test
    void givenNoSuitableRoom_whenRequestingAStay_thenStayIsRefusedForNoCompatibleRoom() {
        dormitory.requestAStay(A_NIGHT, traveller, A_ROOM_PACKAGE, A_NUMBER_OF_NIGHTS);

        assertEquals(RefusalReason.NO_COMPATIBLE_ROOM, theStay().getRefusalReason());
    }

    @Test
    void givenTravellerAlreadyStaying_whenRequestingAStay_thenStayIsRefusedForAlreadyStaying() {
        dormitory.configureARoom(A_NIGHT, room);
        dormitory.requestAStay(A_NIGHT, traveller, A_ROOM_PACKAGE, A_NUMBER_OF_NIGHTS);

        dormitory.requestAStay(A_NIGHT, traveller, A_ROOM_PACKAGE, A_NUMBER_OF_NIGHTS);

        assertEquals(RefusalReason.ALREADY_STAYING, traveller.getStays().getAllStays().getLast().getRefusalReason());
    }

    @Test
    void givenTravellerAlreadyStaying_whenRequestingAStay_thenNoOtherPlaceIsRetained() {
        dormitory.configureARoom(A_NIGHT, room);
        dormitory.requestAStay(A_NIGHT, traveller, A_ROOM_PACKAGE, A_NUMBER_OF_NIGHTS);

        dormitory.requestAStay(A_NIGHT, traveller, A_ROOM_PACKAGE, A_NUMBER_OF_NIGHTS);

        assertEquals(A_CAPACITY - 1, room.getRoomFreeSpaces());
    }

    private Stay theStay() {
        return traveller.getStays().getAllStays().getFirst();
    }
}
