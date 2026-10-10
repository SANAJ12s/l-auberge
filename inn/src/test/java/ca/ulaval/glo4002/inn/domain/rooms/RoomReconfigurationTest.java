package ca.ulaval.glo4002.inn.domain.rooms; // adjust to RoomReconfiguration's package

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.ActionContext;
import ca.ulaval.glo4002.inn.domain.rooms.actions.RoomReconfiguration;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.Operation;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.Reason;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.RejectedRooms;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RoomReconfigurationTest {

    private static final int A_NIGHT = 3;
    private static final Operation AN_OPERATION = Operation.RECONFIGURE;
    private static final Reason A_REASON = Reason.ROOM_NOT_EMPTY;

    RoomReconfiguration reconfiguration;

    @Mock
    private Room room;
    @Mock
    private ActionContext context;
    @Mock
    private Rooms rooms;
    @Mock
    private RejectedRooms rejectedRooms;

    @BeforeEach
    void setUp() {
        reconfiguration = new RoomReconfiguration(room);
    }

    @Test
    void givenInvalidRoom_whenExecute_thenNothingHappens() {
        when(room.isValidRoom()).thenReturn(false);

        reconfiguration.execute(context);

        verifyNoInteractions(context);
    }

    @Test
    void givenValidNonRejectableRoom_whenExecute_thenRoomIsReconfigured() {
        givenValidRoom();
        when(rooms.reconfigIsRejectable(room)).thenReturn(false);

        reconfiguration.execute(context);

        verify(rooms).reconfigure(room);
    }

    @Test
    void givenValidNonRejectableRoom_whenExecute_thenRoomIsNotRejected() {
        givenValidRoom();
        when(rooms.reconfigIsRejectable(room)).thenReturn(false);

        reconfiguration.execute(context);

        verify(context, never()).rejectedRooms();
    }

    @Test
    void givenRejectableRoom_whenExecute_thenRoomIsRejectedWithReason() {
        givenValidRoom();
        givenRejectableRoom();

        reconfiguration.execute(context);

        verify(rejectedRooms).reject(room, A_NIGHT, AN_OPERATION, A_REASON);
    }

    @Test
    void givenRejectableRoom_whenExecute_thenRoomIsNotReconfigured() {
        givenValidRoom();
        givenRejectableRoom();

        reconfiguration.execute(context);

        verify(rooms, never()).reconfigure(any());
    }

    @Test
    void givenNonExistingRoom_whenExecute_thenRejectedWithRoomNotFound() {
        givenValidRoom();

        when(rooms.reconfigIsRejectable(room)).thenReturn(true);
        when(rooms.rejectionReason(room)).thenReturn(Reason.ROOM_NOT_FOUND);
        when(context.rejectedRooms()).thenReturn(rejectedRooms);
        when(context.night()).thenReturn(A_NIGHT);

        reconfiguration.execute(context);

        verify(rejectedRooms).reject(
                room,
                A_NIGHT,
                Operation.RECONFIGURE,
                Reason.ROOM_NOT_FOUND);
    }

    private void givenValidRoom() {
        when(room.isValidRoom()).thenReturn(true);
        when(context.rooms()).thenReturn(rooms);
    }

    private void givenRejectableRoom() {
        when(rooms.reconfigIsRejectable(room)).thenReturn(true);
        when(context.rejectedRooms()).thenReturn(rejectedRooms);
        when(context.night()).thenReturn(A_NIGHT);
        when(rooms.rejectionReason(room)).thenReturn(A_REASON);
    }
}
