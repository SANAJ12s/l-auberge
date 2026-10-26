package ca.ulaval.glo4002.inn.domain.rooms.actions;

import ca.ulaval.glo4002.inn.domain.Action;
import ca.ulaval.glo4002.inn.domain.Inn;
import ca.ulaval.glo4002.inn.domain.rooms.Room;

public record ReconfigureRoomAction(Room room) implements Action {

    @Override
    public void execute(Inn inn) {
        inn.reconfigureRoom(room);
    }
}
