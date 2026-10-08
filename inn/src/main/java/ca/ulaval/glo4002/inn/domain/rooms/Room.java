package ca.ulaval.glo4002.inn.domain.rooms;

import ca.ulaval.glo4002.inn.domain.rooms.settings.Ambiance;

public class Room {

    private RoomNumber roomNumber;
    private Ambiance ambiance;
    private RoomCapacity roomCapacity;

    public Room(RoomNumber roomNumber, Ambiance ambiance, RoomCapacity roomCapacity) {
        this.roomNumber = roomNumber;
        this.ambiance = ambiance;
        this.roomCapacity = roomCapacity;
    }

    public RoomNumber getRoomNumber() {
        return roomNumber;
    }

    public boolean isValidRoom() {
        return roomNumber.isValid() && ambiance.isValid() && roomCapacity.isValid();
    }
}
