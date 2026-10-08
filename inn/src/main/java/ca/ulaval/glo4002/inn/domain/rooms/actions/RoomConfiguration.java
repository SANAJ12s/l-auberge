package ca.ulaval.glo4002.inn.domain.rooms.actions;

import ca.ulaval.glo4002.inn.domain.Action;
import ca.ulaval.glo4002.inn.domain.ActionContext;
import ca.ulaval.glo4002.inn.domain.rooms.Room;

public record RoomConfiguration(
        Room room) implements Action {

    @Override
    public void execute(ActionContext context) {
        if (!isValid()) {
            return;
        }
        context.rooms().configure(room);
    }

    private boolean isValid() {
        return room.isValidRoom();
    }
}
