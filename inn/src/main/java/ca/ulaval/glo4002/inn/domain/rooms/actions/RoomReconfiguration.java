package ca.ulaval.glo4002.inn.domain.rooms.actions;

import ca.ulaval.glo4002.inn.domain.Action;
import ca.ulaval.glo4002.inn.domain.ActionContext;
import ca.ulaval.glo4002.inn.domain.rooms.Room;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.Operation;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.Reason;

public record RoomReconfiguration(
        Room room) implements Action {

    @Override
    public void execute(ActionContext context) {
        if (!isValid(context)) {
            return;
        }else if (isRejectable(context)) {
            context.rejectedRooms().reject(room, context.night(), Operation.RECONFIGURE, room.rejectionReason(context));
            return;
        }
            context.rooms().reconfigure(room);

    }

    private boolean isValid(ActionContext context) {
        return room.isValidRoom();
    }
    private boolean isRejectable(ActionContext context) {
        return  room.reconfigIsRejectable(context);
    }
}
