package ca.ulaval.glo4002.inn.domain.rooms.actions;

import ca.ulaval.glo4002.inn.domain.Action;
import ca.ulaval.glo4002.inn.domain.ActionContext;
import ca.ulaval.glo4002.inn.domain.rooms.Room;

public record RoomReconfiguration(
        Room room) implements Action {

    @Override
    public void execute(ActionContext context) {
        if (!isValid(context)) {
            return;
        }
        context.rooms().reconfigure(room);
    }

    private boolean isValid(ActionContext context) {
        return room.isValidRoom() && context.rooms().exists(room);
    }
}
