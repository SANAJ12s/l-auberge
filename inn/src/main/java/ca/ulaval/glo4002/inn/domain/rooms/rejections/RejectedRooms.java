package ca.ulaval.glo4002.inn.domain.rooms.rejections;

import java.util.ArrayList;
import java.util.List;

import ca.ulaval.glo4002.inn.domain.rooms.Room;

public class RejectedRooms {

    private ArrayList<RejectedRoom> rejectedRooms = new ArrayList<>();

    public void reject(Room room, int night, Operation operation, Reason reason) {
        RejectedRoom rejectedRoom = new RejectedRoom(room.getRoomNumber(), operation, reason, night);
        rejectedRooms.add(rejectedRoom);
    }

    public ArrayList<RejectedRoom> getAllRejectedRooms() {
        return rejectedRooms;
    }
}
