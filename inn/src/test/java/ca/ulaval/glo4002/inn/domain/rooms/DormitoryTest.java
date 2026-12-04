package ca.ulaval.glo4002.inn.domain.rooms;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.rooms.rejections.RoomRefusal;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Atmosphere;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Gravity;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Requirements;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Temperature;
import ca.ulaval.glo4002.inn.domain.species.Species;
import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.Occupant;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DormitoryTest {

    private static final int A_SMALLER_NUMBER = 1;
    private static final int A_BIGGER_NUMBER = 2;
    private static final RoomNumber A_SMALLER_ROOM_NUMBER = new RoomNumber(A_SMALLER_NUMBER);
    private static final RoomNumber A_BIGGER_ROOM_NUMBER = new RoomNumber(A_BIGGER_NUMBER);
    private static final RoomNumber AN_INCOMPATIBLE_ROOM_NUMBER = new RoomNumber(3);
    private static final int ONE_FREE_PLACE = 1;
    private static final int TWO_FREE_PLACES = 2;
    private static final int THREE_FREE_PLACES = 3;
    private static final int CAPACITY_FOR_ONE_OCCUPANT = 1;
    private static final int CAPACITY_FOR_TWO_OCCUPANTS = 2;
    private static final ExistenceNumber AN_EXISTENCE_NUMBER = new ExistenceNumber("EX-01");
    private static final String A_TRAVELLER_NAME = "Aliqua";
    private static final Requirements AN_REQUIREMENTS = new Requirements(Atmosphere.STANDARD, Gravity.NORMAL,
            Temperature.TEMPERATE);
    private static final Requirements ANOTHER_REQUIREMENTS = new Requirements(Atmosphere.STANDARD, Gravity.HEAVY,
            Temperature.COLD);

    @Mock
    private Species species;
    @Mock
    private Room room;
    @Mock
    private Room anotherRoom;
    @Mock
    private RoomNumber roomNumber;

    private Dormitory dormitory;

    @BeforeEach
    void setUp() {
        dormitory = new Dormitory();
        when(room.getRoomNumber()).thenReturn(roomNumber);
    }

    @Test
    void givenNonExistingRoom_whenGettingRejectionReason_thenReturnRoomNotFound() {
        RoomRefusal reason = dormitory.rejectionReason(room);

        assertEquals(RoomRefusal.ROOM_NOT_FOUND, reason);
    }

    @Test
    void givenOccupiedRoom_whenGettingRejectionReason_thenReturnRoomNotEmpty() {
        when(room.isEmpty()).thenReturn(false);
        dormitory.configure(room);

        RoomRefusal reason = dormitory.rejectionReason(aRoomNumbered(roomNumber));

        assertEquals(RoomRefusal.ROOM_NOT_EMPTY, reason);
    }

    @Test
    void givenEmptyExistingRoom_whenGettingRejectionReasonForNewSettings_thenNoReason() {
        when(room.isEmpty()).thenReturn(true);
        dormitory.configure(room);

        RoomRefusal reason = dormitory.rejectionReason(aRoomNumbered(roomNumber));

        assertNull(reason);
    }

    @Test
    void givenEmptyExistingRoom_whenCheckingReconfigurationWithNewSettings_thenIsNotRejectable() {
        when(room.isEmpty()).thenReturn(true);
        dormitory.configure(room);

        boolean isRejectable = dormitory.reconfigIsRejectable(aRoomNumbered(roomNumber));

        assertFalse(isRejectable);
    }

    @Test
    void givenOccupiedRoom_whenCheckingReconfiguration_thenIsRejectable() {
        when(room.isEmpty()).thenReturn(false);
        dormitory.configure(room);

        boolean isRejectable = dormitory.reconfigIsRejectable(aRoomNumbered(roomNumber));

        assertTrue(isRejectable);
    }

    @Test
    void givenNonExistingRoom_whenCheckingReconfiguration_thenIsRejectable() {
        boolean isRejectable = dormitory.reconfigIsRejectable(room);

        assertTrue(isRejectable);
    }

    @Test
    void givenUnusedRoomNumber_whenCheckingConfiguration_thenIsNotRejectable() {
        boolean isRejectable = dormitory.configIsRejectable(room);

        assertFalse(isRejectable);
    }

    @Test
    void givenExistingRoomNumber_whenCheckingConfiguration_thenIsRejectable() {
        dormitory.configure(room);

        boolean isRejectable = dormitory.configIsRejectable(room);

        assertTrue(isRejectable);
    }

    @Test
    void givenConfiguredRoom_whenReconfiguring_thenRoomIsReplaced() {
        Room newRoom = mock(Room.class);
        when(newRoom.getRoomNumber()).thenReturn(roomNumber);

        dormitory.configure(room);
        dormitory.reconfigure(newRoom);

        assertEquals(List.of(newRoom), dormitory.getAll());
    }

    @Test
    void givenSuitableRoomsWithDifferentFreePlaces_whenFindingSuitableRoom_thenRoomWithFewestFreePlacesIsChosen() {
        givenSuitableRoom(room, TWO_FREE_PLACES);
        when(anotherRoom.getRoomNumber()).thenReturn(A_SMALLER_ROOM_NUMBER);
        givenSuitableRoom(anotherRoom, ONE_FREE_PLACE);

        Room chosenRoom = dormitory.findSuitableRoom(species);

        assertSame(anotherRoom, chosenRoom);
    }

    @Test
    void givenSuitableRoomsWithSameFreePlaces_whenFindingSuitableRoom_thenSmallestRoomNumberIsChosen() {
        when(roomNumber.roomNumber()).thenReturn(A_BIGGER_NUMBER);
        givenSuitableRoom(room, ONE_FREE_PLACE);
        when(anotherRoom.getRoomNumber()).thenReturn(A_SMALLER_ROOM_NUMBER);
        givenSuitableRoom(anotherRoom, ONE_FREE_PLACE);

        Room chosenRoom = dormitory.findSuitableRoom(species);

        assertSame(anotherRoom, chosenRoom);
    }

    @Test
    void givenOnlyFullSuitableRoom_whenFindingSuitableRoom_thenNoRoomIsFound() {
        when(room.isSuitableFor(species)).thenReturn(true);
        when(room.hasFreePlace()).thenReturn(false);
        dormitory.configure(room);

        Room chosenRoom = dormitory.findSuitableRoom(species);

        assertNull(chosenRoom);
    }

    @Test
    void givenNoSuitableRoom_whenFindingSuitableRoom_thenNoRoomIsFound() {
        when(room.isSuitableFor(species)).thenReturn(false);
        dormitory.configure(room);

        Room chosenRoom = dormitory.findSuitableRoom(species);

        assertNull(chosenRoom);
    }

    @Test
    void givenCompatibleRoomWithPendingArrival_whenFindingPrivateRoom_thenNoRoomIsFound() {
        Room bookedRoom = new Room(A_SMALLER_ROOM_NUMBER, AN_REQUIREMENTS, CAPACITY_FOR_TWO_OCCUPANTS);
        bookedRoom.addOccupant(new Occupant(AN_EXISTENCE_NUMBER, A_TRAVELLER_NAME));
        when(species.isSuitedTo(AN_REQUIREMENTS)).thenReturn(true);
        dormitory.configure(bookedRoom);
        dormitory.configure(room);

        Room chosenRoom = dormitory.findSuitablePrivateRoom(species);

        assertNull(chosenRoom);
    }

    @Test
    void givenEmptyRoomsOfDifferentCapacities_whenFindingPrivateRoom_thenSmallestCompatibleRoomIsChosen() {
        when(room.getRoomNumber()).thenReturn(A_BIGGER_ROOM_NUMBER);
        when(anotherRoom.getRoomNumber()).thenReturn(A_SMALLER_ROOM_NUMBER);
        givenSuitableEmptyRoom(room, TWO_FREE_PLACES);
        givenSuitableEmptyRoom(anotherRoom, THREE_FREE_PLACES);
        dormitory.configure(new Room(AN_INCOMPATIBLE_ROOM_NUMBER, ANOTHER_REQUIREMENTS, CAPACITY_FOR_ONE_OCCUPANT));

        Room chosenRoom = dormitory.findSuitablePrivateRoom(species);

        assertSame(room, chosenRoom);
    }

    @Test
    void givenSuitableEmptyRoomsOfSameCapacity_whenFindingPrivateRoom_thenSmallestRoomNumberIsChosen() {
        givenRoomNumberedAfterAnotherRoom();
        givenSuitableEmptyRoom(room, TWO_FREE_PLACES);
        givenSuitableEmptyRoom(anotherRoom, TWO_FREE_PLACES);

        Room chosenRoom = dormitory.findSuitablePrivateRoom(species);

        assertSame(anotherRoom, chosenRoom);
    }

    @Test
    void givenAmbiancesInDifferentRooms_whenListingOccupiedAmbiances_thenSortedByLowestRoomNumber() {
        givenRoomNumberedAfterAnotherRoom();
        givenOccupiedRoom(room, AN_REQUIREMENTS);
        givenOccupiedRoom(anotherRoom, ANOTHER_REQUIREMENTS);

        List<Requirements> requirements = dormitory.occupiedAmbiancesByLowestRoomNumber();

        assertEquals(List.of(ANOTHER_REQUIREMENTS, AN_REQUIREMENTS), requirements);
    }

    @Test
    void givenTwoRoomsOfSameAmbiance_whenListingOccupiedAmbiances_thenAmbianceIsListedOnce() {
        givenRoomNumberedAfterAnotherRoom();
        givenOccupiedRoom(room, AN_REQUIREMENTS);
        givenOccupiedRoom(anotherRoom, AN_REQUIREMENTS);

        List<Requirements> requirements = dormitory.occupiedAmbiancesByLowestRoomNumber();

        assertEquals(List.of(AN_REQUIREMENTS), requirements);
    }

    @Test
    void givenRoomWithoutPresentOccupant_whenListingOccupiedAmbiances_thenItsAmbianceIsLeftOut() {
        when(room.hasPresentOccupant()).thenReturn(false);
        dormitory.configure(room);

        List<Requirements> requirements = dormitory.occupiedAmbiancesByLowestRoomNumber();

        assertEquals(List.of(), requirements);
    }

    @Test
    void givenOccupiedRoomOfTheAmbiance_whenClean_thenRoomIsCleaned() {
        givenOccupiedRoom(room, AN_REQUIREMENTS);

        dormitory.clean(AN_REQUIREMENTS);

        verify(room).markCleaned();
    }

    @Test
    void givenRoomWithoutPresentOccupant_whenClean_thenRoomIsNotCleaned() {
        when(room.hasPresentOccupant()).thenReturn(false);
        dormitory.configure(room);

        dormitory.clean(AN_REQUIREMENTS);

        verify(room, never()).markCleaned();
    }

    @Test
    void givenCurrentRoomSuitedToTarget_whenRehouse_thenOccupantKeepsItsRoom() {
        when(room.isSuitableFor(species)).thenReturn(true);
        dormitory.configure(room);

        RoomNumber newRoomNumber = dormitory.rehouse(AN_EXISTENCE_NUMBER, roomNumber, species);

        assertSame(roomNumber, newRoomNumber);
    }

    @Test
    void givenAnotherSuitableRoom_whenRehouse_thenOccupantMovesToThatRoom() {
        dormitory.configure(room);
        givenAnotherRoomSuitedToTarget();

        dormitory.rehouse(AN_EXISTENCE_NUMBER, roomNumber, species);

        verify(room).moveOccupantTo(AN_EXISTENCE_NUMBER, anotherRoom);
    }

    @Test
    void givenNoOtherSuitableRoom_whenRehouse_thenNoRoomIsFound() {
        dormitory.configure(room);

        RoomNumber newRoomNumber = dormitory.rehouse(AN_EXISTENCE_NUMBER, roomNumber, species);

        assertNull(newRoomNumber);
    }

    @Test
    void givenPrivatelyHeldRoom_whenRehouse_thenOccupiedRoomIsNotChosen() {
        when(room.isPrivatelyHeldBy(AN_EXISTENCE_NUMBER)).thenReturn(true);
        dormitory.configure(room);
        when(anotherRoom.getRoomNumber()).thenReturn(A_SMALLER_ROOM_NUMBER);
        when(anotherRoom.isSuitableFor(species)).thenReturn(true);
        dormitory.configure(anotherRoom);

        RoomNumber newRoomNumber = dormitory.rehouse(AN_EXISTENCE_NUMBER, roomNumber, species);

        assertNull(newRoomNumber);
    }

    private void givenAnotherRoomSuitedToTarget() {
        when(anotherRoom.getRoomNumber()).thenReturn(A_SMALLER_ROOM_NUMBER);
        when(anotherRoom.isSuitableFor(species)).thenReturn(true);
        when(anotherRoom.hasFreePlace()).thenReturn(true);
        dormitory.configure(anotherRoom);
    }

    private void givenRoomNumberedAfterAnotherRoom() {
        when(roomNumber.roomNumber()).thenReturn(A_BIGGER_NUMBER);
        when(anotherRoom.getRoomNumber()).thenReturn(A_SMALLER_ROOM_NUMBER);
    }

    private void givenOccupiedRoom(Room occupiedRoom, Requirements requirements) {
        when(occupiedRoom.hasPresentOccupant()).thenReturn(true);
        when(occupiedRoom.getAmbiance()).thenReturn(requirements);
        dormitory.configure(occupiedRoom);
    }

    private void givenSuitableRoom(Room suitableRoom, int freePlaces) {
        when(suitableRoom.isSuitableFor(species)).thenReturn(true);
        when(suitableRoom.hasFreePlace()).thenReturn(true);
        when(suitableRoom.getRoomFreeSpaces()).thenReturn(freePlaces);
        dormitory.configure(suitableRoom);
    }

    private void givenSuitableEmptyRoom(Room suitableRoom, int freePlaces) {
        when(suitableRoom.isEmpty()).thenReturn(true);
        givenSuitableRoom(suitableRoom, freePlaces);
    }

    private Room aRoomNumbered(RoomNumber number) {
        Room newSettings = mock(Room.class);
        when(newSettings.getRoomNumber()).thenReturn(number);
        return newSettings;
    }
}
