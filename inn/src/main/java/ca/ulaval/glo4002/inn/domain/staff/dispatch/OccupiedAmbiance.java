package ca.ulaval.glo4002.inn.domain.staff.dispatch;

import java.util.List;

import ca.ulaval.glo4002.inn.domain.rooms.RoomNumber;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Requirements;

public record OccupiedAmbiance(Requirements requirements, List<RoomNumber> roomNumbers, int presentOccupants) {

    public OccupiedAmbiance {
        roomNumbers = List.copyOf(roomNumbers);
    }
}
