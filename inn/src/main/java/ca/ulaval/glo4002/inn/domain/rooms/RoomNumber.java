package ca.ulaval.glo4002.inn.domain.rooms;

public record RoomNumber(int roomNumber) {

    public boolean isValid() {
        return roomNumber > 0;
    }
}
