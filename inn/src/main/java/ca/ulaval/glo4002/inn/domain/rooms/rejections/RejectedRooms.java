package ca.ulaval.glo4002.inn.domain.rooms.rejections;

import java.util.ArrayList;

import ca.ulaval.glo4002.inn.domain.rooms.Room;

public class RejectedRooms extends ArrayList<RejectedRoom> {

    public void reject(Room room, int night, Operation operation, Reason reason) {
        RejectedRoom rejectedRoom = new RejectedRoom(room.getRoomNumber(), operation, reason, night);
        this.add(rejectedRoom);
    }
}
