package ca.ulaval.glo4002.inn.domain;

import ca.ulaval.glo4002.inn.domain.pantry.Pantry;
import ca.ulaval.glo4002.inn.domain.rooms.Rooms;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.RejectedRooms;
import ca.ulaval.glo4002.inn.domain.travellers.Travellers;

public record ActionContext(
        int night,
        Pantry pantry,
        Rooms rooms,
        RejectedRooms rejectedRooms,
        Travellers travellers) {
}
