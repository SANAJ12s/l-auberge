package ca.ulaval.glo4002.inn.domain.staff.dispatch;

import java.util.List;

public record HousekeepingStatus(List<OccupiedAmbiance> occupiedAmbiances) {

    public HousekeepingStatus {
        occupiedAmbiances = List.copyOf(occupiedAmbiances);
    }
}
