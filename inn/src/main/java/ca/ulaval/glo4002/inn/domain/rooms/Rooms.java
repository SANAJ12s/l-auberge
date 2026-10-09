package ca.ulaval.glo4002.inn.domain.rooms;

import ca.ulaval.glo4002.inn.domain.rooms.rejections.RejectedRooms;

import java.util.HashMap;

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
}
