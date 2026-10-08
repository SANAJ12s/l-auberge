package ca.ulaval.glo4002.inn.domain.rooms;

public record RoomFreeSpaces(int roomFreeSpaces) {

    public boolean isValid() {
        return roomFreeSpaces > 0;
    }
}
