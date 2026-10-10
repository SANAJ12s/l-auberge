package ca.ulaval.glo4002.inn.domain.rooms;

import java.util.HashMap;

import ca.ulaval.glo4002.inn.domain.rooms.rejections.Reason;

public class Rooms extends HashMap<RoomNumber, Room> {

    public void configure(Room room) {
        this.put(room.getRoomNumber(), room);
    }

    public void reconfigure(Room room) {
        this.replace(room.getRoomNumber(), room);
    }

    public boolean exists(Room room) {
        return this.containsKey(room.getRoomNumber());
    }

    public Reason rejectionReason(Room room) {
        if (!exists(room)) {
            return Reason.ROOM_NOT_FOUND;
        }
        // TODO REASON WHEN ROOM EMPTY
        return null;
    }

    public boolean configIsRejectable(Room room) {
        return exists(room);
    }

    public boolean reconfigIsRejectable(Room room) {
        return !exists(room);// TODO VERIFY ROOM EMPTY
    }
}
