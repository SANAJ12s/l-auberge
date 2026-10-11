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

    private List<Occupant> occupants;

    public Room(RoomNumber roomNumber, Ambiance ambiance, RoomCapacity roomCapacity) {
        this.roomNumber = roomNumber;
        this.ambiance = ambiance;
        this.roomCapacity = roomCapacity;
        this.occupants = new ArrayList<Occupant>();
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
        return new RoomFreeSpaces(roomCapacity.capacity() - occupants.size()); // TODO implementer free spaces -> max - occupants
    }

    public List<Occupant> getOccupants() {
        return occupants;
    }

    public boolean isEmpty() {
        return occupants.isEmpty();
    }

    public void addOccupant(Occupant occupant) {
        occupants.add(occupant);
    }

    public void checkoutOccupant(Occupant occupant) {
        occupants.remove(occupant);
    }

    public boolean isSuitableFor(Species species) {
        return ambiance.equals(species.getSuitableAmbiance());
    }

    public boolean isTravellerInRoom(ExistanceNumber existenceNumber) {
        return occupants.contains(existenceNumber);
    }
}
