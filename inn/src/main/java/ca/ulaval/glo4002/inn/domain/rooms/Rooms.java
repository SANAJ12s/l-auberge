package ca.ulaval.glo4002.inn.domain.rooms;

import java.util.Comparator;
import java.util.HashMap;

import ca.ulaval.glo4002.inn.domain.rooms.rejections.Operation;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.Reason;
import ca.ulaval.glo4002.inn.domain.travellers.Species;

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
        if (!existingRoom(room).isEmpty()) {
            return Reason.ROOM_NOT_EMPTY;
        }
        return null;
    }

    public boolean configIsRejectable(Room room) {
        return exists(room);
    }

    public boolean reconfigIsRejectable(Room room) {
        return !exists(room) || !existingRoom(room).isEmpty();
    }

    public Room findSuitableRoom(Species species) {
        return this.values()
                .stream()
                .filter(room -> room.isSuitableFor(species))
                .filter(Room::hasFreePlace)
                .min(Comparator.comparingInt((Room room) -> room.getRoomFreeSpaces().roomFreeSpaces())
                        .thenComparingInt(room -> room.getRoomNumber().roomNumber()))
                .orElse(null);
    }

    private Room existingRoom(Room room) {
        return this.get(room.getRoomNumber());
    }
}
