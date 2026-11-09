package ca.ulaval.glo4002.inn.domain.rooms;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.rooms.rejections.Operation;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.Reason;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.RejectedRoom;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.RejectedRooms;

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
        assertTrue(rejectedRooms.getAllRejectedRooms().isEmpty());
    }

    @Test
    void givenRejectedRoom_whenCheckingRejection_thenContainsCorrectInformation() {
        when(room.getRoomNumber()).thenReturn(roomNumber);

        rejectedRooms.reject(
                room,
                A_NIGHT,
                Operation.RECONFIGURE,
                Reason.ROOM_NOT_FOUND);

        RejectedRoom rejection = rejectedRooms.getAllRejectedRooms().getFirst();

        assertEquals(roomNumber, rejection.roomNumber());
        assertEquals(Operation.RECONFIGURE, rejection.operation());
        assertEquals(Reason.ROOM_NOT_FOUND, rejection.reason());
        assertEquals(A_NIGHT, rejection.rejectedNight());
    }

    @Test
    void givenMultipleRejections_whenCheckingList_thenPreservesOrder() {
        when(room.getRoomNumber()).thenReturn(roomNumber);

        rejectedRooms.reject(
                room, 3, Operation.SETUP,
                Reason.ROOM_NUMBER_ALREADY_USED);

        rejectedRooms.reject(
                room, 4, Operation.RECONFIGURE,
                Reason.ROOM_NOT_EMPTY);

        assertEquals(2, rejectedRooms.getAllRejectedRooms().size());
        assertEquals(Operation.SETUP, rejectedRooms.getAllRejectedRooms().getFirst().operation());
        assertEquals(Operation.RECONFIGURE, rejectedRooms.getAllRejectedRooms().getLast().operation());
    }
}
