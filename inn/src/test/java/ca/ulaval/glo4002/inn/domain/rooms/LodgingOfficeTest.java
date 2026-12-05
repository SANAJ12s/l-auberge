package ca.ulaval.glo4002.inn.domain.rooms;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.inn.domain.rooms.rejections.Operation;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.RejectedRoom;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.RoomRefusal;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Atmosphere;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Gravity;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Requirements;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Temperature;
import ca.ulaval.glo4002.inn.domain.species.Species;
import ca.ulaval.glo4002.inn.domain.species.SpeciesFactory;
import ca.ulaval.glo4002.inn.domain.species.SpeciesType;
import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.HomeDimension;
import ca.ulaval.glo4002.inn.domain.travellers.Traveller;
import ca.ulaval.glo4002.inn.domain.travellers.stays.RoomPackage;
import ca.ulaval.glo4002.inn.domain.travellers.stays.Status;
import ca.ulaval.glo4002.inn.domain.travellers.stays.Stay;
import ca.ulaval.glo4002.inn.domain.travellers.stays.StayRefusal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LodgingOfficeTest {

    private static final int A_NIGHT = 3;
    private static final RoomNumber A_ROOM_NUMBER = new RoomNumber(1);
    private static final RoomNumber AN_UNKNOWN_ROOM_NUMBER = new RoomNumber(9);
    private static final Species A_SPECIES = new SpeciesFactory()
            .createSpecies(SpeciesType.QUIDAM);
    private static final Requirements AN_REQUIREMENTS_FOR_THE_SPECIES = new Requirements(Atmosphere.STANDARD,
            Gravity.NORMAL, Temperature.TEMPERATE);
    private static final Requirements ANOTHER_REQUIREMENTS = new Requirements(Atmosphere.HUMID, Gravity.LIGHT,
            Temperature.COLD);
    private static final int A_CAPACITY = 2;
    private static final int AN_INVALID_CAPACITY = 0;
    private static final RoomPackage A_ROOM_PACKAGE = RoomPackage.COMFORT;
    private static final int A_NUMBER_OF_NIGHTS = 3;

    private LodgingOffice lodgingOffice;
    private Room room;
    private Traveller traveller;

    @BeforeEach
    void setUp() {
        lodgingOffice = new LodgingOffice();
        room = new Room(A_ROOM_NUMBER, AN_REQUIREMENTS_FOR_THE_SPECIES, A_CAPACITY);
        traveller = new Traveller(new ExistenceNumber("EX-4417-Q"), "Aliqua", A_SPECIES, 100, HomeDimension.SALARIA);
    }

    @Test
    void givenInvalidRoom_whenConfiguringARoom_thenRoomIsNeitherKeptNorRejected() {
        Room invalidRoom = new Room(A_ROOM_NUMBER, AN_REQUIREMENTS_FOR_THE_SPECIES, AN_INVALID_CAPACITY);

        lodgingOffice.configureARoom(A_NIGHT, invalidRoom);

        assertTrue(lodgingOffice.getDormitory().getAll().isEmpty());
        assertTrue(lodgingOffice.getRejectedRooms().getAll().isEmpty());
    }

    @Test
    void whenConfiguringARoom_thenRoomIsAvailable() {
        lodgingOffice.configureARoom(A_NIGHT, room);

        assertEquals(List.of(room), lodgingOffice.getDormitory().getAll());
    }

    @Test
    void givenRoomNumberAlreadyUsed_whenConfiguringARoom_thenSetupIsRejected() {
        lodgingOffice.configureARoom(A_NIGHT, room);
        Room roomWithSameNumber = new Room(A_ROOM_NUMBER, ANOTHER_REQUIREMENTS, A_CAPACITY);

        lodgingOffice.configureARoom(A_NIGHT, roomWithSameNumber);

        RejectedRoom expectedRejection = new RejectedRoom(A_ROOM_NUMBER, Operation.SETUP,
                RoomRefusal.ROOM_NUMBER_ALREADY_USED, A_NIGHT);
        assertEquals(List.of(expectedRejection), lodgingOffice.getRejectedRooms().getAll());
    }

    @Test
    void givenRoomNumberAlreadyUsed_whenConfiguringARoom_thenExistingRoomIsKept() {
        lodgingOffice.configureARoom(A_NIGHT, room);
        Room roomWithSameNumber = new Room(A_ROOM_NUMBER, ANOTHER_REQUIREMENTS, A_CAPACITY);

        lodgingOffice.configureARoom(A_NIGHT, roomWithSameNumber);

        assertEquals(List.of(room), lodgingOffice.getDormitory().getAll());
    }

    @Test
    void givenInvalidSettings_whenReconfiguringARoom_thenRoomIsNeitherChangedNorRejected() {
        lodgingOffice.configureARoom(A_NIGHT, room);
        Room invalidSettings = new Room(A_ROOM_NUMBER, ANOTHER_REQUIREMENTS, AN_INVALID_CAPACITY);

        lodgingOffice.reconfigureARoom(A_NIGHT, invalidSettings);

        assertEquals(List.of(room), lodgingOffice.getDormitory().getAll());
        assertTrue(lodgingOffice.getRejectedRooms().getAll().isEmpty());
    }

    @Test
    void givenEmptyRoom_whenReconfiguringARoom_thenRoomTakesTheNewSettings() {
        lodgingOffice.configureARoom(A_NIGHT, room);
        Room newSettings = new Room(A_ROOM_NUMBER, ANOTHER_REQUIREMENTS, A_CAPACITY);

        lodgingOffice.reconfigureARoom(A_NIGHT, newSettings);

        assertEquals(List.of(newSettings), lodgingOffice.getDormitory().getAll());
    }

    @Test
    void givenUnknownRoom_whenReconfiguringARoom_thenRejectedForRoomNotFound() {
        Room unknownRoom = new Room(AN_UNKNOWN_ROOM_NUMBER, ANOTHER_REQUIREMENTS, A_CAPACITY);

        lodgingOffice.reconfigureARoom(A_NIGHT, unknownRoom);

        RejectedRoom expectedRejection = new RejectedRoom(AN_UNKNOWN_ROOM_NUMBER, Operation.RECONFIGURE,
                RoomRefusal.ROOM_NOT_FOUND, A_NIGHT);
        assertEquals(List.of(expectedRejection), lodgingOffice.getRejectedRooms().getAll());
    }

    @Test
    void givenOccupiedRoom_whenReconfiguringARoom_thenRejectedForRoomNotEmpty() {
        lodgingOffice.configureARoom(A_NIGHT, room);
        lodgingOffice.requestAStay(A_NIGHT, traveller, A_ROOM_PACKAGE, A_NUMBER_OF_NIGHTS);
        Room newSettings = new Room(A_ROOM_NUMBER, ANOTHER_REQUIREMENTS, A_CAPACITY);

        lodgingOffice.reconfigureARoom(A_NIGHT, newSettings);

        RejectedRoom expectedRejection = new RejectedRoom(A_ROOM_NUMBER, Operation.RECONFIGURE,
                RoomRefusal.ROOM_NOT_EMPTY, A_NIGHT);
        assertEquals(List.of(expectedRejection), lodgingOffice.getRejectedRooms().getAll());
    }

    @Test
    void whenRequestingAStay_thenStayIsReservedAtTheCurrentNight() {
        lodgingOffice.configureARoom(A_NIGHT, room);

        lodgingOffice.requestAStay(A_NIGHT, traveller, A_ROOM_PACKAGE, A_NUMBER_OF_NIGHTS);

        assertEquals(A_NIGHT, theStay().getReservedAtNight());
    }

    @Test
    void givenSuitableRoom_whenRequestingAStay_thenStayIsBookedInThatRoom() {
        lodgingOffice.configureARoom(A_NIGHT, room);

        lodgingOffice.requestAStay(A_NIGHT, traveller, A_ROOM_PACKAGE, A_NUMBER_OF_NIGHTS);

        assertEquals(Status.BOOKED, theStay().getStatus());
        assertEquals(A_ROOM_NUMBER, theStay().getRoomNumber());
    }

    @Test
    void givenSuitableRoom_whenRequestingAStay_thenPlaceIsRetainedInTheRoom() {
        lodgingOffice.configureARoom(A_NIGHT, room);

        lodgingOffice.requestAStay(A_NIGHT, traveller, A_ROOM_PACKAGE, A_NUMBER_OF_NIGHTS);

        assertEquals(A_CAPACITY - 1, room.getRoomFreeSpaces());
    }

    @Test
    void givenNoSuitableRoom_whenRequestingAStay_thenStayIsRefusedForNoCompatibleRoom() {
        lodgingOffice.requestAStay(A_NIGHT, traveller, A_ROOM_PACKAGE, A_NUMBER_OF_NIGHTS);

        assertEquals(StayRefusal.NO_COMPATIBLE_ROOM, theStay().getRefusalReason());
    }

    @Test
    void givenTravellerAlreadyStaying_whenRequestingAStay_thenStayIsRefusedForAlreadyStaying() {
        lodgingOffice.configureARoom(A_NIGHT, room);
        lodgingOffice.requestAStay(A_NIGHT, traveller, A_ROOM_PACKAGE, A_NUMBER_OF_NIGHTS);

        lodgingOffice.requestAStay(A_NIGHT, traveller, A_ROOM_PACKAGE, A_NUMBER_OF_NIGHTS);

        assertEquals(StayRefusal.ALREADY_STAYING,
                traveller.getStayHistory().getAll().getLast().getRefusalReason());
    }

    @Test
    void givenTravellerAlreadyStayingInTheOnlyRoomNowFull_whenRequestingAStay_thenStayIsRefusedForAlreadyStaying() {
        lodgingOffice.configureARoom(A_NIGHT, new Room(A_ROOM_NUMBER, AN_REQUIREMENTS_FOR_THE_SPECIES, 1));
        lodgingOffice.requestAStay(A_NIGHT, traveller, A_ROOM_PACKAGE, A_NUMBER_OF_NIGHTS);

        lodgingOffice.requestAStay(A_NIGHT, traveller, A_ROOM_PACKAGE, A_NUMBER_OF_NIGHTS);

        assertEquals(StayRefusal.ALREADY_STAYING,
                traveller.getStayHistory().getAll().getLast().getRefusalReason());
    }

    @Test
    void givenTravellerAlreadyStaying_whenRequestingAStay_thenNoOtherPlaceIsRetained() {
        lodgingOffice.configureARoom(A_NIGHT, room);
        lodgingOffice.requestAStay(A_NIGHT, traveller, A_ROOM_PACKAGE, A_NUMBER_OF_NIGHTS);

        lodgingOffice.requestAStay(A_NIGHT, traveller, A_ROOM_PACKAGE, A_NUMBER_OF_NIGHTS);

        assertEquals(A_CAPACITY - 1, room.getRoomFreeSpaces());
    }

    @Test
    void givenACopy_whenConfiguringARoomInTheCopy_thenTheOriginalHasNoRoom() {
        LodgingOffice copy = lodgingOffice.copy();

        copy.configureARoom(A_NIGHT, room);

        assertTrue(lodgingOffice.getDormitory().getAll().isEmpty());
    }

    private Stay theStay() {
        return traveller.getStayHistory().getAll().getFirst();
    }
}
