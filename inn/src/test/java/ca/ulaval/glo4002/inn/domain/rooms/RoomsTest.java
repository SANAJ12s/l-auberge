package ca.ulaval.glo4002.inn.domain.rooms;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.rooms.rejections.Reason;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RoomsTest {

    @Mock
    private Room room;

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
    void givenExistingRoom_whenCheckingReconfiguration_thenIsNotRejectable() {
        rooms.configure(room);

        boolean isRejectable = rooms.reconfigIsRejectable(room);

        assertFalse(isRejectable);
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
}
