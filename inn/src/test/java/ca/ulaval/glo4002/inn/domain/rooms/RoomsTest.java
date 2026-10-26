package ca.ulaval.glo4002.inn.domain.rooms;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.rooms.rejections.Reason;
import ca.ulaval.glo4002.inn.domain.travellers.Species;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RoomsTest {

    private static final Species A_SPECIES = Species.QUIDAM;
    private static final int A_SMALLER_NUMBER = 1;
    private static final int A_BIGGER_NUMBER = 2;
    private static final RoomNumber A_SMALLER_ROOM_NUMBER = new RoomNumber(A_SMALLER_NUMBER);
    private static final int ONE_FREE_PLACE = 1;
    private static final int TWO_FREE_PLACES = 2;

    @Mock
    private Room room;
    @Mock
    private Room anotherRoom;
    @Mock
    private RoomNumber roomNumber;

    private Rooms rooms;

    @BeforeEach
    void setUp() {
        rooms = new Rooms();
        when(room.getRoomNumber()).thenReturn(roomNumber);
    }

    @Test
    void givenNonExistingRoom_whenGettingRejectionReason_thenReturnRoomNotFound() {
        Reason reason = rooms.rejectionReason(room);

        assertEquals(Reason.ROOM_NOT_FOUND, reason);
    }

    @Test
    void givenOccupiedRoom_whenGettingRejectionReason_thenReturnRoomNotEmpty() {
        when(room.isEmpty()).thenReturn(false);
        rooms.configure(room);

        Reason reason = rooms.rejectionReason(aRoomNumbered(roomNumber));

        assertEquals(Reason.ROOM_NOT_EMPTY, reason);
    }

    @Test
    void givenEmptyExistingRoom_whenGettingRejectionReasonForNewSettings_thenNoReason() {
        when(room.isEmpty()).thenReturn(true);
        rooms.configure(room);

        Reason reason = rooms.rejectionReason(aRoomNumbered(roomNumber));

        assertNull(reason);
    }

    @Test
    void givenEmptyExistingRoom_whenCheckingReconfigurationWithNewSettings_thenIsNotRejectable() {
        when(room.isEmpty()).thenReturn(true);
        rooms.configure(room);

        boolean isRejectable = rooms.reconfigIsRejectable(aRoomNumbered(roomNumber));

        assertFalse(isRejectable);
    }

    @Test
    void givenOccupiedRoom_whenCheckingReconfiguration_thenIsRejectable() {
        when(room.isEmpty()).thenReturn(false);
        rooms.configure(room);

        boolean isRejectable = rooms.reconfigIsRejectable(aRoomNumbered(roomNumber));

        assertTrue(isRejectable);
    }

    @Test
    void givenNonExistingRoom_whenCheckingReconfiguration_thenIsRejectable() {
        boolean isRejectable = rooms.reconfigIsRejectable(room);

        assertTrue(isRejectable);
    }

    @Test
    void givenUnusedRoomNumber_whenCheckingConfiguration_thenIsNotRejectable() {
        boolean isRejectable = rooms.configIsRejectable(room);

        assertFalse(isRejectable);
    }

    @Test
    void givenExistingRoomNumber_whenCheckingConfiguration_thenIsRejectable() {
        rooms.configure(room);

        boolean isRejectable = rooms.configIsRejectable(room);

        assertTrue(isRejectable);
    }

    @Test
    void givenConfiguredRoom_whenReconfiguring_thenRoomIsReplaced() {
        Room newRoom = mock(Room.class);
        when(newRoom.getRoomNumber()).thenReturn(roomNumber);

        rooms.configure(room);
        rooms.reconfigure(newRoom);

        assertSame(newRoom, rooms.get(roomNumber));
    }

    @Test
    void givenSuitableRoomsWithDifferentFreePlaces_whenFindingSuitableRoom_thenRoomWithFewestFreePlacesIsChosen() {
        givenSuitableRoom(room, TWO_FREE_PLACES);
        when(anotherRoom.getRoomNumber()).thenReturn(A_SMALLER_ROOM_NUMBER);
        givenSuitableRoom(anotherRoom, ONE_FREE_PLACE);

        Room chosenRoom = rooms.findSuitableRoom(A_SPECIES);

        assertSame(anotherRoom, chosenRoom);
    }

    @Test
    void givenSuitableRoomsWithSameFreePlaces_whenFindingSuitableRoom_thenSmallestRoomNumberIsChosen() {
        when(roomNumber.roomNumber()).thenReturn(A_BIGGER_NUMBER);
        givenSuitableRoom(room, ONE_FREE_PLACE);
        when(anotherRoom.getRoomNumber()).thenReturn(A_SMALLER_ROOM_NUMBER);
        givenSuitableRoom(anotherRoom, ONE_FREE_PLACE);

        Room chosenRoom = rooms.findSuitableRoom(A_SPECIES);

        assertSame(anotherRoom, chosenRoom);
    }

    @Test
    void givenOnlyFullSuitableRoom_whenFindingSuitableRoom_thenNoRoomIsFound() {
        when(room.isSuitableFor(A_SPECIES)).thenReturn(true);
        when(room.hasFreePlace()).thenReturn(false);
        rooms.configure(room);

        Room chosenRoom = rooms.findSuitableRoom(A_SPECIES);

        assertNull(chosenRoom);
    }

    @Test
    void givenNoSuitableRoom_whenFindingSuitableRoom_thenNoRoomIsFound() {
        when(room.isSuitableFor(A_SPECIES)).thenReturn(false);
        rooms.configure(room);

        Room chosenRoom = rooms.findSuitableRoom(A_SPECIES);

        assertNull(chosenRoom);
    }

    private void givenSuitableRoom(Room suitableRoom, int freePlaces) {
        when(suitableRoom.isSuitableFor(A_SPECIES)).thenReturn(true);
        when(suitableRoom.hasFreePlace()).thenReturn(true);
        when(suitableRoom.getRoomFreeSpaces()).thenReturn(freePlaces);
        rooms.configure(suitableRoom);
    }

    private Room aRoomNumbered(RoomNumber number) {
        Room newSettings = mock(Room.class);
        when(newSettings.getRoomNumber()).thenReturn(number);
        return newSettings;
    }
}

/*
 *
 * @Test void givenInvalidRoom_whenConfigureRoom_thenNothingHappens() {
 * when(room.isValidRoom()).thenReturn(false);
 *
 * inn.configureRoom(room);
 *
 * verifyNoInteractions(rooms, rejectedRooms); }
 *
 * @Test void
 * givenValidNonRejectableRoom_whenConfigureRoom_thenRoomIsConfigured() {
 * when(room.isValidRoom()).thenReturn(true);
 *
 * inn.configureRoom(room);
 *
 * verify(rooms).configure(room); }
 *
 * @Test void
 * givenValidNonRejectableRoom_whenConfigureRoom_thenRoomIsNotRejected() {
 * when(room.isValidRoom()).thenReturn(true);
 *
 * inn.configureRoom(room);
 *
 * verifyNoInteractions(rejectedRooms); }
 *
 * @Test void
 * givenRejectableRoom_whenConfigureRoom_thenRoomIsRejectedWithReason() {
 * givenConfigRejectableRoom();
 *
 * inn.configureRoom(room);
 *
 * verify(rejectedRooms).reject(room, A_NIGHT, Operation.SETUP,
 * Reason.ROOM_NUMBER_ALREADY_USED); }
 *
 * @Test void givenRejectableRoom_whenConfigureRoom_thenRoomIsNotConfigured() {
 * givenConfigRejectableRoom();
 *
 * inn.configureRoom(room);
 *
 * verify(rooms, never()).configure(room); }
 *
 * @Test void givenInvalidRoom_whenReconfigureRoom_thenNothingHappens() {
 * when(room.isValidRoom()).thenReturn(false);
 *
 * inn.reconfigureRoom(room);
 *
 * verifyNoInteractions(rooms, rejectedRooms); }
 *
 * @Test void
 * givenValidNonRejectableRoom_whenReconfigureRoom_thenRoomIsReconfigured() {
 * when(room.isValidRoom()).thenReturn(true);
 *
 * inn.reconfigureRoom(room);
 *
 * verify(rooms).reconfigure(room); }
 *
 * @Test void
 * givenValidNonRejectableRoom_whenReconfigureRoom_thenRoomIsNotRejected() {
 * when(room.isValidRoom()).thenReturn(true);
 *
 * inn.reconfigureRoom(room);
 *
 * verifyNoInteractions(rejectedRooms); }
 *
 * @Test void
 * givenRoomNotEmpty_whenReconfigureRoom_thenRoomIsRejectedWithReason() {
 * givenReconfigRejectableRoom(Reason.ROOM_NOT_EMPTY);
 *
 * inn.reconfigureRoom(room);
 *
 * verify(rejectedRooms).reject(room, A_NIGHT, Operation.RECONFIGURE,
 * Reason.ROOM_NOT_EMPTY); }
 *
 * @Test void
 * givenRejectableRoom_whenReconfigureRoom_thenRoomIsNotReconfigured() {
 * givenReconfigRejectableRoom(Reason.ROOM_NOT_EMPTY);
 *
 * inn.reconfigureRoom(room);
 *
 * verify(rooms, never()).reconfigure(any()); }
 *
 * @Test void
 * givenNonExistingRoom_whenReconfigureRoom_thenRejectedWithRoomNotFound() {
 * givenReconfigRejectableRoom(Reason.ROOM_NOT_FOUND);
 *
 * inn.reconfigureRoom(room);
 *
 * verify(rejectedRooms).reject(room, A_NIGHT, Operation.RECONFIGURE,
 * Reason.ROOM_NOT_FOUND); }
 *
 * private void givenConfigRejectableRoom() {
 * when(room.isValidRoom()).thenReturn(true);
 * when(rooms.configIsRejectable(room)).thenReturn(true); }
 *
 * private void givenReconfigRejectableRoom(Reason reason) {
 * when(room.isValidRoom()).thenReturn(true);
 * when(rooms.reconfigIsRejectable(room)).thenReturn(true);
 * when(rooms.rejectionReason(room)).thenReturn(reason); }
 *
 * @Test void whenRequestAStay_thenStayIsAddedToTheTraveller() {
 * when(travellers.findOrCreateTraveller(A_TRAVELLER)).thenReturn(knownTraveller
 * );
 *
 * // inn.requestAStay(A_TRAVELLER, A_ROOM_PACKAGE, A_NUMBER_OF_NIGHTS);
 *
 * verify(knownTraveller).addStay(any()); }
 *
 * @Test void whenRequestAStay_thenStayIsReservedAtCurrentNight() {
 * when(travellers.findOrCreateTraveller(A_TRAVELLER)).thenReturn(knownTraveller
 * );
 *
 * // inn.requestAStay(A_TRAVELLER, A_ROOM_PACKAGE, A_NUMBER_OF_NIGHTS);
 *
 * assertEquals(A_NIGHT, addedStay().getReservedAtNight().night()); }
 *
 * @Test void givenZeroNights_whenRequestAStay_thenTravellerIsNotRegistered() {
 * // inn.requestAStay(A_TRAVELLER, A_ROOM_PACKAGE, ZERO_NIGHTS);
 *
 * verify(travellers, never()).findOrCreateTraveller(any()); }
 *
 * @Test void
 * givenNullRoomPackage_whenRequestAStay_thenTravellerIsNotRegistered() { //
 * inn.requestAStay(A_TRAVELLER, null, A_NUMBER_OF_NIGHTS);
 *
 * verify(travellers, never()).findOrCreateTraveller(any()); }
 *
 * @Test void givenSuitableRoom_whenRequestAStay_thenStayIsBookedInThatRoom() {
 * givenSuitableRoomForKnownTraveller();
 * when(room.getRoomNumber()).thenReturn(A_ROOM_NUMBER);
 *
 * // inn.requestAStay(A_TRAVELLER, A_ROOM_PACKAGE, A_NUMBER_OF_NIGHTS);
 *
 * Stay stay = addedStay(); assertEquals(Status.BOOKED, stay.getStatus());
 * assertEquals(A_ROOM_NUMBER, stay.getRoomNumber()); }
 *
 * @Test void
 * givenSuitableRoom_whenRequestAStay_thenPlaceIsRetainedForTheTraveller() {
 * givenSuitableRoomForKnownTraveller();
 * when(room.getRoomNumber()).thenReturn(A_ROOM_NUMBER);
 *
 * // inn.requestAStay(A_TRAVELLER, A_ROOM_PACKAGE, A_NUMBER_OF_NIGHTS);
 *
 * verify(room).addOccupant(THE_TRAVELLER_AS_OCCUPANT); }
 *
 * @Test void
 * givenNoSuitableRoom_whenRequestAStay_thenStayIsRefusedForNoCompatibleRoom() {
 * when(travellers.findOrCreateTraveller(A_TRAVELLER)).thenReturn(knownTraveller
 * );
 *
 * // inn.requestAStay(A_TRAVELLER, A_ROOM_PACKAGE, A_NUMBER_OF_NIGHTS);
 *
 * Stay stay = addedStay(); assertEquals(Status.REFUSED, stay.getStatus());
 * assertEquals(RefusalReason.NO_COMPATIBLE_ROOM, stay.getRefusalReason()); }
 *
 * @Test void
 * givenTravellerIsAlreadyStaying_whenRequestAStay_thenStayIsRefusedForAlreadyStaying
 * () { givenSuitableRoomForKnownTraveller();
 * when(knownTraveller.hasAlreadyBookedAStay()).thenReturn(true);
 *
 * // inn.requestAStay(A_TRAVELLER, A_ROOM_PACKAGE, A_NUMBER_OF_NIGHTS);
 *
 * Stay stay = addedStay(); assertEquals(Status.REFUSED, stay.getStatus());
 * assertEquals(RefusalReason.ALREADY_STAYING, stay.getRefusalReason()); }
 *
 * @Test void
 * givenTravellerIsAlreadyStaying_whenRequestAStay_thenNoPlaceIsRetained() {
 * givenSuitableRoomForKnownTraveller();
 * when(knownTraveller.hasAlreadyBookedAStay()).thenReturn(true);
 *
 * // inn.requestAStay(A_TRAVELLER, A_ROOM_PACKAGE, A_NUMBER_OF_NIGHTS);
 *
 * verify(room, never()).addOccupant(any()); }
 *
 * @Test void whenRequestAStay_thenStayIsAddedToTheTraveller() {
 * when(travellers.findOrCreateTraveller(A_TRAVELLER)).thenReturn(knownTraveller
 * );
 *
 * // inn.requestAStay(A_TRAVELLER, A_ROOM_PACKAGE, A_NUMBER_OF_NIGHTS);
 *
 * verify(knownTraveller).addStay(any()); }
 *
 * @Test void whenRequestAStay_thenStayIsReservedAtCurrentNight() {
 * when(travellers.findOrCreateTraveller(A_TRAVELLER)).thenReturn(knownTraveller
 * );
 *
 * // inn.requestAStay(A_TRAVELLER, A_ROOM_PACKAGE, A_NUMBER_OF_NIGHTS);
 *
 * assertEquals(A_NIGHT, addedStay().getReservedAtNight().night()); }
 *
 * @Test void givenZeroNights_whenRequestAStay_thenTravellerIsNotRegistered() {
 * // inn.requestAStay(A_TRAVELLER, A_ROOM_PACKAGE, ZERO_NIGHTS);
 *
 * verify(travellers, never()).findOrCreateTraveller(any()); }
 *
 * @Test void
 * givenNullRoomPackage_whenRequestAStay_thenTravellerIsNotRegistered() { //
 * inn.requestAStay(A_TRAVELLER, null, A_NUMBER_OF_NIGHTS);
 *
 * verify(travellers, never()).findOrCreateTraveller(any()); }
 *
 * @Test void givenSuitableRoom_whenRequestAStay_thenStayIsBookedInThatRoom() {
 * givenSuitableRoomForKnownTraveller();
 * when(room.getRoomNumber()).thenReturn(A_ROOM_NUMBER);
 *
 * // inn.requestAStay(A_TRAVELLER, A_ROOM_PACKAGE, A_NUMBER_OF_NIGHTS);
 *
 * Stay stay = addedStay(); assertEquals(Status.BOOKED, stay.getStatus());
 * assertEquals(A_ROOM_NUMBER, stay.getRoomNumber()); }
 *
 * @Test void
 * givenSuitableRoom_whenRequestAStay_thenPlaceIsRetainedForTheTraveller() {
 * givenSuitableRoomForKnownTraveller();
 * when(room.getRoomNumber()).thenReturn(A_ROOM_NUMBER);
 *
 * // inn.requestAStay(A_TRAVELLER, A_ROOM_PACKAGE, A_NUMBER_OF_NIGHTS);
 *
 * verify(room).addOccupant(THE_TRAVELLER_AS_OCCUPANT); }
 *
 * @Test void
 * givenNoSuitableRoom_whenRequestAStay_thenStayIsRefusedForNoCompatibleRoom() {
 * when(travellers.findOrCreateTraveller(A_TRAVELLER)).thenReturn(knownTraveller
 * );
 *
 * // inn.requestAStay(A_TRAVELLER, A_ROOM_PACKAGE, A_NUMBER_OF_NIGHTS);
 *
 * Stay stay = addedStay(); assertEquals(Status.REFUSED, stay.getStatus());
 * assertEquals(RefusalReason.NO_COMPATIBLE_ROOM, stay.getRefusalReason()); }
 *
 * @Test void
 * givenTravellerIsAlreadyStaying_whenRequestAStay_thenStayIsRefusedForAlreadyStaying
 * () { givenSuitableRoomForKnownTraveller();
 * when(knownTraveller.hasAlreadyBookedAStay()).thenReturn(true);
 *
 * // inn.requestAStay(A_TRAVELLER, A_ROOM_PACKAGE, A_NUMBER_OF_NIGHTS);
 *
 * Stay stay = addedStay(); assertEquals(Status.REFUSED, stay.getStatus());
 * assertEquals(RefusalReason.ALREADY_STAYING, stay.getRefusalReason()); }
 *
 * @Test void
 * givenTravellerIsAlreadyStaying_whenRequestAStay_thenNoPlaceIsRetained() {
 * givenSuitableRoomForKnownTraveller();
 * when(knownTraveller.hasAlreadyBookedAStay()).thenReturn(true);
 *
 * // inn.requestAStay(A_TRAVELLER, A_ROOM_PACKAGE, A_NUMBER_OF_NIGHTS);
 *
 * verify(room, never()).addOccupant(any()); }
 */
