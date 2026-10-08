package ca.ulaval.glo4002.inn.domain.rooms;

public record RoomCapacity(int capacity) {

    public boolean isValid() {
        return capacity > 0;
    }
}
