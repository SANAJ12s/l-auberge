package ca.ulaval.glo4002.inn.domain.rooms;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.rooms.rejections.Reason;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Ambiance;
import ca.ulaval.glo4002.inn.domain.travellers.Species;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RoomsTest {

    private static final Species A_SPECIES = Species.QUIDAM;
    private static final int A_SMALLER_NUMBER = 1;
    private static final int A_BIGGER_NUMBER = 2;
    private static final RoomNumber A_SMALLER_ROOM_NUMBER = new RoomNumber(A_SMALLER_NUMBER);
    private static final int ONE_FREE_PLACE = 1;
    private static final int TWO_FREE_PLACES = 2;
    private static final Ambiance AN_AMBIANCE = A_SPECIES.getSuitableAmbiance();
    private static final Ambiance ANOTHER_AMBIANCE = Species.MENHIR.getSuitableAmbiance();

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

    @Test
    void givenAmbiancesInDifferentRooms_whenOccupiedAmbiancesByLowestRoomNumber_thenTheyAreOrderedByTheirLowestRoomNumber() {
        when(roomNumber.roomNumber()).thenReturn(A_BIGGER_NUMBER);
        when(anotherRoom.getRoomNumber()).thenReturn(A_SMALLER_ROOM_NUMBER);
        givenOccupiedRoom(room, AN_AMBIANCE);
        givenOccupiedRoom(anotherRoom, ANOTHER_AMBIANCE);

        List<Ambiance> ambiances = rooms.occupiedAmbiancesByLowestRoomNumber();

        assertEquals(List.of(ANOTHER_AMBIANCE, AN_AMBIANCE), ambiances);
    }

    @Test
    void givenTwoRoomsOfTheSameAmbiance_whenOccupiedAmbiancesByLowestRoomNumber_thenTheAmbianceAppearsOnce() {
        when(roomNumber.roomNumber()).thenReturn(A_BIGGER_NUMBER);
        when(anotherRoom.getRoomNumber()).thenReturn(A_SMALLER_ROOM_NUMBER);
        givenOccupiedRoom(room, AN_AMBIANCE);
        givenOccupiedRoom(anotherRoom, AN_AMBIANCE);

        List<Ambiance> ambiances = rooms.occupiedAmbiancesByLowestRoomNumber();

        assertEquals(List.of(AN_AMBIANCE), ambiances);
    }

    @Test
    void givenARoomWithoutPresentOccupant_whenOccupiedAmbiancesByLowestRoomNumber_thenItsAmbianceIsLeftOut() {
        when(room.hasPresentOccupant()).thenReturn(false);
        rooms.configure(room);

        List<Ambiance> ambiances = rooms.occupiedAmbiancesByLowestRoomNumber();

        assertEquals(List.of(), ambiances);
    }

    @Test
    void givenAnAmbiance_whenClean_thenItsRoomsWithPresentOccupantsAreCleaned() {
        givenOccupiedRoom(room, AN_AMBIANCE);

        rooms.clean(AN_AMBIANCE);

        verify(room).markCleaned();
    }

    @Test
    void givenARoomWithoutPresentOccupant_whenClean_thenItIsNotCleaned() {
        when(room.hasPresentOccupant()).thenReturn(false);
        rooms.configure(room);

        rooms.clean(AN_AMBIANCE);

        verify(room, never()).markCleaned();
    }

    private void givenOccupiedRoom(Room occupiedRoom, Ambiance ambiance) {
        when(occupiedRoom.hasPresentOccupant()).thenReturn(true);
        when(occupiedRoom.getAmbiance()).thenReturn(ambiance);
        rooms.configure(occupiedRoom);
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
