package ca.ulaval.glo4002.inn.domain.rooms;

import java.util.ArrayList;
import java.util.List;

import ca.ulaval.glo4002.inn.domain.rooms.settings.Requirements;
import ca.ulaval.glo4002.inn.domain.species.Species;
import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.Occupant;

public class Room {

    private RoomNumber roomNumber;
    private Requirements requirements;
    private int roomCapacity;
    private final List<Occupant> occupants;
    private Boolean cleanedLastNight;

    public Room(RoomNumber roomNumber, Requirements requirements, int roomCapacity) {
        this.roomNumber = roomNumber;
        this.requirements = requirements;
        this.roomCapacity = roomCapacity;
        this.occupants = new ArrayList<>();
    }

    public Room(RoomNumber roomNumber, Requirements requirements, int roomCapacity, List<Occupant> occupants,
            Boolean cleanedLastNight) {
        this.roomNumber = roomNumber;
        this.requirements = requirements;
        this.roomCapacity = roomCapacity;
        this.occupants = new ArrayList<>(occupants);
        this.cleanedLastNight = cleanedLastNight;
    }

    public Room copy() {
        return new Room(roomNumber, requirements, roomCapacity, occupants.stream().map(Occupant::copy).toList(),
                cleanedLastNight);
    }

    public RoomNumber getRoomNumber() {
        return roomNumber;
    }

    public Requirements getAmbiance() {
        return requirements;
    }

    public int getRoomCapacity() {
        return roomCapacity;
    }

    public boolean isValidRoom() {
        return roomNumber.isValid() && roomCapacity > 0;
    }

    public int getRoomFreeSpaces() {
        if (occupants.stream().anyMatch(Occupant::hasPrivateRoom)) {
            return 0;
        }
        return roomCapacity - occupants.size();
    }

    public List<Occupant> getOccupants() {
        return List.copyOf(occupants);
    }

    public boolean isEmpty() {
        return occupants.isEmpty();
    }

    public boolean hasFreePlace() {
        return getRoomFreeSpaces() > 0;
    }

    public void addOccupant(Occupant occupant) {
        occupants.add(occupant);
    }

    public void releasePlace(ExistenceNumber existenceNumber) {
        occupants.removeIf(occupant -> occupant.existenceNumber().equals(existenceNumber));
    }

    public boolean isSuitableFor(Species species) {
        return species.isSuitedTo(requirements);
    }

    public boolean isPrivatelyHeldBy(ExistenceNumber existenceNumber) {
        return occupants.stream()
                .anyMatch(occupant -> occupant.existenceNumber().equals(existenceNumber)
                        && occupant.hasPrivateRoom());
    }

    public void moveOccupantTo(ExistenceNumber existenceNumber, Room destination) {
        List<Occupant> moving = occupants.stream()
                .filter(occupant -> occupant.existenceNumber().equals(existenceNumber))
                .toList();
        occupants.removeAll(moving);
        moving.forEach(destination::addOccupant);
    }

    public void checkIn(ExistenceNumber existenceNumber) {
        occupants.stream()
                .filter(occupant -> occupant.existenceNumber().equals(existenceNumber))
                .forEach(Occupant::checkIn);
    }

    public boolean hasPresentOccupant() {
        return occupants.stream().anyMatch(Occupant::isPresent);
    }

    public int countPresentOccupants() {
        return (int) occupants.stream().filter(Occupant::isPresent).count();
    }

    public void markCleaned() {
        cleanedLastNight = true;
    }

    public void markUncleaned() {
        cleanedLastNight = false;
    }

    public boolean isDirty() {
        return !isEmpty() && !wasCleanedLastNight();
    }

    private boolean wasCleanedLastNight() {
        return Boolean.TRUE.equals(cleanedLastNight);
    }

    public Boolean getCleanedLastNight() {
        return cleanedLastNight;
    }
}
