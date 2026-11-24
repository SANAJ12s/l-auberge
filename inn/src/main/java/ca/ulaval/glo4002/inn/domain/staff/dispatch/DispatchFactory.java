package ca.ulaval.glo4002.inn.domain.staff.dispatch;

import ca.ulaval.glo4002.inn.domain.pantry.Pantry;
import ca.ulaval.glo4002.inn.domain.rooms.Rooms;
import ca.ulaval.glo4002.inn.domain.travellers.Travellers;

public class DispatchFactory {

    public Dispatch create(Workplace workplace, Travellers travellers, int night) {
        return switch (workplace) {
            case Rooms rooms -> new HousekeepingDispatch(rooms, night);
            case Pantry pantry -> new KitchenDispatch(pantry, travellers, night);
            default -> throw new IllegalArgumentException(
                    "No dispatch for workplace " + workplace.getClass().getSimpleName());
        };
    }
}
