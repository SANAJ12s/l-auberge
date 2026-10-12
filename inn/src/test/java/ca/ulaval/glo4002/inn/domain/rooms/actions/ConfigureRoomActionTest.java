package ca.ulaval.glo4002.inn.domain.rooms.actions;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.ActionContext;
import ca.ulaval.glo4002.inn.domain.rooms.Room;
import ca.ulaval.glo4002.inn.domain.rooms.Rooms;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.Operation;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.Reason;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.RejectedRooms;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ConfigureRoomActionTest {

    private static final int A_NIGHT = 3;
    private static final Operation AN_OPERATION = Operation.SETUP;
    private static final Reason A_REASON = Reason.ROOM_NUMBER_ALREADY_USED;

    ConfigureRoomAction configuration;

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
        configuration = new ConfigureRoomAction(room);
    }

    @Test
    void givenInvalidRoom_whenExecute_thenNothingHappens() {
        when(room.isValidRoom()).thenReturn(false);

        configuration.execute(context);

        verifyNoInteractions(context);
    }

    @Test
    void givenValidNonRejectableRoom_whenExecute_thenRoomIsConfigured() {
        givenValidRoom();
        when(rooms.configIsRejectable(room)).thenReturn(false);

        configuration.execute(context);

        verify(rooms).configure(room);
    }

    @Test
    void givenValidNonRejectableRoom_whenExecute_thenRoomIsNotRejected() {
        givenValidRoom();
        when(rooms.configIsRejectable(room)).thenReturn(false);

        configuration.execute(context);

        verify(context, never()).rejectedRooms();
    }

    @Test
    void givenRejectableRoom_whenExecute_thenRoomIsRejectedWithReason() {
        givenValidRoom();
        givenRejectableRoom();

        configuration.execute(context);

        verify(rejectedRooms).reject(room, A_NIGHT, AN_OPERATION, A_REASON);
    }

    @Test
    void givenRejectableRoom_whenExecute_thenRoomIsNotConfigured() {
        givenValidRoom();
        givenRejectableRoom();

        configuration.execute(context);

        verify(rooms, never()).configure(room);
    }

    private void givenValidRoom() {
        when(room.isValidRoom()).thenReturn(true);
        when(context.rooms()).thenReturn(rooms);
    }

    private void givenRejectableRoom() {
        when(rooms.configIsRejectable(room)).thenReturn(true);
        when(context.rejectedRooms()).thenReturn(rejectedRooms);
        when(context.night()).thenReturn(A_NIGHT);
    }
}
