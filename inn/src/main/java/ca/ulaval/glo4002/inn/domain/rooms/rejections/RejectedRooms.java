package ca.ulaval.glo4002.inn.domain.rooms.rejections;

import java.util.ArrayList;
import java.util.List;

import ca.ulaval.glo4002.inn.domain.rooms.Room;

public class RejectedRooms {

    private final List<RejectedRoom> rejectedRooms;

    public RejectedRooms() {
        this.rejectedRooms = new ArrayList<>();
    }

    public RejectedRooms(List<RejectedRoom> rejectedRooms) {
        this.rejectedRooms = new ArrayList<>(rejectedRooms);
    }

    public RejectedRooms copy() {
        return new RejectedRooms(rejectedRooms);
    }

    public void reject(Room room, int night, Operation operation, RoomRefusal reason) {
        rejectedRooms.add(new RejectedRoom(room.getRoomNumber(), operation, reason, night));
    }

    public List<RejectedRoom> getAll() {
        return List.copyOf(rejectedRooms);
    }
}
