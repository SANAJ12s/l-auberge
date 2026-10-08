package ca.ulaval.glo4002.inn.domain;

import ca.ulaval.glo4002.inn.domain.pantry.Pantry;
import ca.ulaval.glo4002.inn.domain.rooms.Rooms;

public record ActionContext(
        int night,
        Pantry pantry,
        Rooms rooms) {
}
