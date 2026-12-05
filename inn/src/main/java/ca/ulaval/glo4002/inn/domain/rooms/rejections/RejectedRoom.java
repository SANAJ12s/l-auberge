package ca.ulaval.glo4002.inn.domain.rooms.rejections;

import ca.ulaval.glo4002.inn.domain.rooms.RoomNumber;

public record RejectedRoom(
        RoomNumber roomNumber,
        Operation operation,
        RoomRefusal reason,
        int rejectedNight) {
}
