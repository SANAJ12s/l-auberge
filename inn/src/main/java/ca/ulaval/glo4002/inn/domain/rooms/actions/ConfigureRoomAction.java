package ca.ulaval.glo4002.inn.domain.rooms.actions;

import ca.ulaval.glo4002.inn.domain.Action;
import ca.ulaval.glo4002.inn.domain.ActionContext;
import ca.ulaval.glo4002.inn.domain.rooms.Room;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.Operation;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.Reason;

public record ConfigureRoomAction(
        Room room) implements Action {

    @Override
    public void execute(ActionContext context) {
        if (!isValid()) {
            return;
        }
        if (configIsRejectable(context)) {
            rejectRoom(context);
        } else {
            context.rooms().configure(room);
        }
    }

    private boolean isValid() {
        return room.isValidRoom();
    }

    private boolean configIsRejectable(ActionContext context) {
        return context.rooms().configIsRejectable(room);
    }

    private void rejectRoom(ActionContext context) {
        context.rejectedRooms().reject(room, context.night(), Operation.SETUP, Reason.ROOM_NUMBER_ALREADY_USED);
    }
}
