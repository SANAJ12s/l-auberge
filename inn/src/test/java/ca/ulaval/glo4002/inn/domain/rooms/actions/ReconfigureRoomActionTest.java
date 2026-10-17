package ca.ulaval.glo4002.inn.domain.rooms.actions;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.Inn;
import ca.ulaval.glo4002.inn.domain.rooms.Room;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class ReconfigureRoomActionTest {

    @Mock
    private Inn inn;
    @Mock
    private Room room;

    @Test
    void whenExecute_thenInnReconfiguresRoom() {
        ReconfigureRoomAction reconfiguration = new ReconfigureRoomAction(room);

        reconfiguration.execute(inn);

        verify(inn).reconfigureRoom(room);
    }
}
