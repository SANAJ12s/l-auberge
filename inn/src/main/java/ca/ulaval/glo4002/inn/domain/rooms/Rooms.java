package ca.ulaval.glo4002.inn.domain.rooms;

import java.util.*;

import ca.ulaval.glo4002.inn.domain.rooms.rejections.Reason;
import ca.ulaval.glo4002.inn.domain.travellers.Species;

public class Rooms extends TreeMap<RoomNumber, Room> {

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
        if (!room.isEmpty()) {
            return Reason.ROOM_NOT_EMPTY;
        }
        return null;
    }

    public boolean configIsRejectable(Room room) {
        return exists(room);
    }

    public boolean reconfigIsRejectable(Room room) {
        return !(exists(room) && room.isEmpty());
    }

    public Room findSuitableRoom(Species species) {
        return this.values().stream()
                .filter(room -> room.isSuitableFor(species))
                .max(
                        Comparator.comparing(
                                (Room room) -> room.getRoomCapacity().capacity()
                        ).thenComparing(
                                room -> -room.getRoomNumber().roomNumber()
                        )
                )
                .orElse(null);
    }
}
