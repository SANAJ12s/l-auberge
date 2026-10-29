package ca.ulaval.glo4002.inn.domain.rooms;

import java.util.ArrayList;
import java.util.List;

import ca.ulaval.glo4002.inn.domain.rooms.settings.Ambiance;
import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.Occupant;
import ca.ulaval.glo4002.inn.domain.travellers.Species;

public class Room {

    private RoomNumber roomNumber;
    private Ambiance ambiance;
    private int roomCapacity;
    private final List<Occupant> occupants;
    private Boolean cleanedLastNight;

    public Room(RoomNumber roomNumber, Ambiance ambiance, int roomCapacity) {
        this.roomNumber = roomNumber;
        this.ambiance = ambiance;
        this.roomCapacity = roomCapacity;
        this.occupants = new ArrayList<>();
    }

    public Room(RoomNumber roomNumber, Ambiance ambiance, int roomCapacity, List<Occupant> occupants,
            Boolean cleanedLastNight) {
        this.roomNumber = roomNumber;
        this.ambiance = ambiance;
        this.roomCapacity = roomCapacity;
        this.occupants = new ArrayList<>(occupants);
        this.cleanedLastNight = cleanedLastNight;
    }

    public RoomNumber getRoomNumber() {
        return roomNumber;
    }

    public Ambiance getAmbiance() {
        return ambiance;
    }

    public int getRoomCapacity() {
        return roomCapacity;
    }

    public boolean isValidRoom() {
        return roomNumber.isValid() && ambiance.isValid() && roomCapacity > 0;
    }

    public int getRoomFreeSpaces() {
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
        return ambiance.equals(species.getSuitableAmbiance());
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
