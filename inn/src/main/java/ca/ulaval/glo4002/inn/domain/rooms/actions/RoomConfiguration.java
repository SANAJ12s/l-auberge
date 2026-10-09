package ca.ulaval.glo4002.inn.domain.rooms.actions;

import ca.ulaval.glo4002.inn.domain.Action;
import ca.ulaval.glo4002.inn.domain.ActionContext;
import ca.ulaval.glo4002.inn.domain.rooms.Room;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.Operation;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.Reason;

public record RoomConfiguration(
        Room room) implements Action {

    @Override
    public void execute(ActionContext context) {
        if (!isValid(context)) {
            return;
        }
        else if (configIsRejectable(context)) {
            context.rejectedRooms().reject(room, context.night(), Operation.SETUP, Reason.ROOM_NUMBER_ALREADY_USED);
            return;
        }
        context.rooms().configure(room);
    }

    private boolean isValid(ActionContext context) {
        return room.isValidRoom();
    }

    private boolean configIsRejectable(ActionContext context) {
        return room.configIsRejectable(context);
    }
}
