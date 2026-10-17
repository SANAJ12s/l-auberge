package ca.ulaval.glo4002.inn.domain.rooms;

import java.util.ArrayList;
import java.util.List;

import ca.ulaval.glo4002.inn.domain.rooms.settings.Ambiance;
import ca.ulaval.glo4002.inn.domain.travellers.ExistanceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.Occupant;
import ca.ulaval.glo4002.inn.domain.travellers.Species;

public class Room {

    private RoomNumber roomNumber;
    private Ambiance ambiance;
    private RoomCapacity roomCapacity;
    private final List<Occupant> occupants;

    public Room(RoomNumber roomNumber, Ambiance ambiance, RoomCapacity roomCapacity) {
        this.roomNumber = roomNumber;
        this.ambiance = ambiance;
        this.roomCapacity = roomCapacity;
        this.occupants = new ArrayList<>();
    }

    public Room(RoomNumber roomNumber, Ambiance ambiance, RoomCapacity roomCapacity, ArrayList<Occupant> occupants) {
        this.roomNumber = roomNumber;
        this.ambiance = ambiance;
        this.roomCapacity = roomCapacity;
        this.occupants = occupants;
    }

    public RoomNumber getRoomNumber() {
        return roomNumber;
    }

    public Ambiance getAmbiance() {
        return ambiance;
    }

    public RoomCapacity getRoomCapacity() {
        return roomCapacity;
    }

    public boolean isValidRoom() {
        return roomNumber.isValid() && ambiance.isValid() && roomCapacity.isValid();
    }

    public RoomFreeSpaces getRoomFreeSpaces() {
        return new RoomFreeSpaces(roomCapacity.capacity() - occupants.size());
    }

    public List<Occupant> getOccupants() {
        return List.copyOf(occupants);
    }

    public boolean isEmpty() {
        return occupants.isEmpty();
    }

    public boolean hasFreePlace() {
        return getRoomFreeSpaces().roomFreeSpaces() > 0;
    }

    public void addOccupant(Occupant occupant) {
        occupants.add(occupant);
    }

    public void releasePlace(ExistanceNumber existanceNumber) {
        occupants.removeIf(occupant -> occupant.existanceNumber().equals(existanceNumber));
    }

    public boolean isSuitableFor(Species species) {
        return ambiance.equals(species.getSuitableAmbiance());
    }
}
