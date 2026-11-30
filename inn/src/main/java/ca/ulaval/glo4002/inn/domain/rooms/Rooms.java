package ca.ulaval.glo4002.inn.domain.rooms;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

import ca.ulaval.glo4002.inn.domain.rooms.rejections.RoomRefusal;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Requirements;
import ca.ulaval.glo4002.inn.domain.species.Form;
import ca.ulaval.glo4002.inn.domain.species.Species;
import ca.ulaval.glo4002.inn.domain.staff.dispatch.HousekeepingAssignment;
import ca.ulaval.glo4002.inn.domain.staff.dispatch.HousekeepingSite;
import ca.ulaval.glo4002.inn.domain.staff.dispatch.HousekeepingStatus;
import ca.ulaval.glo4002.inn.domain.staff.dispatch.OccupiedAmbiance;
import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;

public class Rooms implements HousekeepingSite {

    private final Map<RoomNumber, Room> rooms = new HashMap<>();

    public Rooms() {
    }

    public Rooms(List<Room> rooms) {
        rooms.forEach(this::configure);
    }

    public void configure(Room room) {
        rooms.put(room.getRoomNumber(), room);
    }

    public void reconfigure(Room room) {
        rooms.replace(room.getRoomNumber(), room);
    }

    public boolean exists(Room room) {
        return rooms.containsKey(room.getRoomNumber());
    }

    public RoomRefusal rejectionReason(Room room) {
        if (!exists(room)) {
            return RoomRefusal.ROOM_NOT_FOUND;
        }
        if (!existingRoom(room).isEmpty()) {
            return RoomRefusal.ROOM_NOT_EMPTY;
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
        return findSuitableRoom(species, Room::hasFreePlace);
    }

    public Room findSuitablePrivateRoom(Species species) {
        return findSuitableRoom(species, room -> room.isEmpty() && room.hasFreePlace());
    }

    private Room findSuitableRoom(Species species, Predicate<Room> isAvailable) {
        return rooms.values()
                .stream()
                .filter(room -> room.isSuitableFor(species))
                .filter(isAvailable)
                .min(Comparator.comparingInt(Room::getRoomFreeSpaces)
                        .thenComparingInt(room -> room.getRoomNumber().roomNumber()))
                .orElse(null);
    }

    public void checkIn(RoomNumber roomNumber, ExistenceNumber existenceNumber) {
        rooms.get(roomNumber).checkIn(existenceNumber);
    }

    public void releasePlace(RoomNumber roomNumber, ExistenceNumber existenceNumber) {
        rooms.get(roomNumber).releasePlace(existenceNumber);
    }

    public List<Room> getAll() {
        return List.copyOf(rooms.values());
    }

    private Room existingRoom(Room room) {
        return rooms.get(room.getRoomNumber());
    }

    public List<Requirements> occupiedAmbiancesByLowestRoomNumber() {
        return occupiedRoomsByNumber()
                .stream()
                .map(Room::getAmbiance)
                .distinct()
                .toList();
    }

    public List<Room> occupiedRoomsWith(Requirements requirements) {
        return occupiedRoomsByNumber()
                .stream()
                .filter(room -> room.getAmbiance().equals(requirements))
                .toList();
    }

    private List<Room> occupiedRoomsByNumber() {
        return rooms.values()
                .stream()
                .filter(Room::hasPresentOccupant)
                .sorted(Comparator.comparingInt(room -> room.getRoomNumber().roomNumber()))
                .toList();
    }

    @Override
    public HousekeepingStatus statusAt(int night) {
        List<OccupiedAmbiance> ambiances = occupiedAmbiancesByLowestRoomNumber()
                .stream()
                .map(this::occupiedAmbiance)
                .toList();
        return new HousekeepingStatus(ambiances);
    }

    @Override
    public void prepare(HousekeepingAssignment assignment) {
        resetCleaning();
        assignment.cleanedAmbiances().forEach(this::clean);
    }

    private OccupiedAmbiance occupiedAmbiance(Requirements requirements) {
        List<Room> occupiedRooms = occupiedRoomsWith(requirements);
        List<RoomNumber> roomNumbers = occupiedRooms.stream().map(Room::getRoomNumber).toList();
        int presentOccupants = occupiedRooms.stream().mapToInt(Room::countPresentOccupants).sum();
        return new OccupiedAmbiance(requirements, roomNumbers, presentOccupants);
    }

    public void resetCleaning() {
        rooms.values().forEach(Room::markUncleaned);
    }

    public void clean(Requirements requirements) {
        occupiedRoomsWith(requirements).forEach(Room::markCleaned);
    }

    public RoomNumber rehouse(ExistenceNumber existenceNumber, RoomNumber previousRoom, Form target) {
        Room currentRoom = rooms.get(previousRoom);
        if (currentRoom.isSuitableFor(target)) {
            return previousRoom;
        }

        Room newRoom = findNewRoomFor(currentRoom, existenceNumber, target);
        if (newRoom == null) {
            return null;
        }

        currentRoom.moveOccupantTo(existenceNumber, newRoom);
        return newRoom.getRoomNumber();
    }

    private Room findNewRoomFor(Room currentRoom, ExistenceNumber existenceNumber, Form target) {
        if (currentRoom.isPrivatelyHeldBy(existenceNumber)) {
            return findSuitablePrivateRoom(target);
        }
        return findSuitableRoom(target);
    }
}
