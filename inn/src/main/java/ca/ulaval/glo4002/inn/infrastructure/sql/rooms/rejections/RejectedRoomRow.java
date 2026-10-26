package ca.ulaval.glo4002.inn.infrastructure.sql.rooms.rejections;

public record RejectedRoomRow(int roomNumber, String operation, String reason, int rejectedNight) {
}
