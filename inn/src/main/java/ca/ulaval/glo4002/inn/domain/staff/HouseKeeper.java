package ca.ulaval.glo4002.inn.domain.staff;

import java.util.List;

import ca.ulaval.glo4002.inn.domain.rooms.RoomNumber;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Requirements;

public record HouseKeeper(
        Requirements requirements,
        List<RoomNumber> roomNumbers,
        int occupants,
        String staffName) {
}
