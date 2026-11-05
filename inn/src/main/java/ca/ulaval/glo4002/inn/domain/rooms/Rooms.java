package ca.ulaval.glo4002.inn.domain.rooms;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;

import ca.ulaval.glo4002.inn.domain.rooms.rejections.Reason;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Ambiance;
import ca.ulaval.glo4002.inn.domain.staff.Employee;
import ca.ulaval.glo4002.inn.domain.staff.HouseKeeper;
import ca.ulaval.glo4002.inn.domain.travellers.Species;

public class Rooms {

    private HashMap<RoomNumber, Room> rooms;

    public void configure(Room room) {
        rooms.put(room.getRoomNumber(), room);
    }

    public void reconfigure(Room room) {
        rooms.replace(room.getRoomNumber(), room);
    }

    public boolean exists(Room room) {
        return rooms.containsKey(room.getRoomNumber());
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
        return rooms.values()
                .stream()
                .filter(room -> room.isSuitableFor(species))
                .filter(Room::hasFreePlace)
                .min(Comparator.comparingInt(Room::getRoomFreeSpaces)
                        .thenComparingInt(room -> room.getRoomNumber().roomNumber()))
                .orElse(null);
    }

    private Room existingRoom(Room room) {
        return rooms.get(room.getRoomNumber());
    }


    private List<Room> getOccupiedRoomsByRoomNumber() {
        return rooms.values()
                .stream()
                .filter(Room::hasPresentOccupant)
                .sorted(Comparator.comparingInt(room -> room.getRoomNumber().roomNumber()))
                .toList();
    }

    private List<Ambiance> getDistinctAmbiances(List<Room> rooms) {
        return rooms.stream()
                .map(Room::getAmbiance)
                .distinct()
                .toList();
    }

    public List<Ambiance> occupiedAmbiancesByLowestRoomNumber() {
        return rooms.values()
                .stream()
                .filter(Room::hasPresentOccupant)
                .sorted(Comparator.comparingInt(room -> room.getRoomNumber().roomNumber()))
                .map(Room::getAmbiance)
                .distinct()
                .toList();
    }

    public List<Room> occupiedRoomsWith(Ambiance ambiance) {
        return rooms.values()
                .stream()
                .filter(Room::hasPresentOccupant)
                .filter(room -> room.getAmbiance().equals(ambiance))
                .sorted(Comparator.comparingInt(room -> room.getRoomNumber().roomNumber()))
                .toList();
    }

    private void resetCleaning() {
        rooms.values().forEach(Room::markUncleaned);
    }

    public void clean(Ambiance ambiance) {
        occupiedRoomsWith(ambiance).forEach(Room::markCleaned);
    }
}
