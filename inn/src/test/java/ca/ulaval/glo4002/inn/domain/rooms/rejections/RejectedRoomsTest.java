package ca.ulaval.glo4002.inn.domain.rooms.rejections;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.rooms.Room;
import ca.ulaval.glo4002.inn.domain.rooms.RoomNumber;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RejectedRoomsTest {

    private static final int A_NIGHT = 3;

    @Mock
    private Room room;

    @Mock
    private RoomNumber roomNumber;

    private RejectedRooms rejectedRooms;

    @BeforeEach
    void setUp() {
        rejectedRooms = new RejectedRooms();
    }

    @Test
    void givenNoRejections_whenCheckingList_thenIsEmpty() {
        assertTrue(rejectedRooms.getAll().isEmpty());
    }

    @Test
    void givenRejectedRoom_whenCheckingRejection_thenContainsCorrectInformation() {
        when(room.getRoomNumber()).thenReturn(roomNumber);

        rejectedRooms.reject(
                room,
                A_NIGHT,
                Operation.RECONFIGURE,
                RoomRefusal.ROOM_NOT_FOUND);

        RejectedRoom rejection = rejectedRooms.getAll().getFirst();

        assertEquals(roomNumber, rejection.roomNumber());
        assertEquals(Operation.RECONFIGURE, rejection.operation());
        assertEquals(RoomRefusal.ROOM_NOT_FOUND, rejection.reason());
        assertEquals(A_NIGHT, rejection.rejectedNight());
    }

    @Test
    void givenMultipleRejections_whenCheckingList_thenPreservesOrder() {
        when(room.getRoomNumber()).thenReturn(roomNumber);

        rejectedRooms.reject(
                room, 3, Operation.SETUP,
                RoomRefusal.ROOM_NUMBER_ALREADY_USED);

        rejectedRooms.reject(
                room, 4, Operation.RECONFIGURE,
                RoomRefusal.ROOM_NOT_EMPTY);

        assertEquals(2, rejectedRooms.getAll().size());
        assertEquals(Operation.SETUP, rejectedRooms.getAll().get(0).operation());
        assertEquals(Operation.RECONFIGURE, rejectedRooms.getAll().get(1).operation());
    }

    @Test
    void givenACopy_whenRejectingInTheCopy_thenTheOriginalHasNoRejection() {
        RejectedRooms copy = rejectedRooms.copy();

        copy.reject(room, A_NIGHT, Operation.SETUP, RoomRefusal.ROOM_NUMBER_ALREADY_USED);

        assertTrue(rejectedRooms.getAll().isEmpty());
    }
}
