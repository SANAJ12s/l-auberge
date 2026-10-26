package ca.ulaval.glo4002.inn.domain.travellers.actions;

import ca.ulaval.glo4002.inn.domain.Action;
import ca.ulaval.glo4002.inn.domain.Inn;
import ca.ulaval.glo4002.inn.domain.rooms.settings.RoomPackage;
import ca.ulaval.glo4002.inn.domain.travellers.Traveller;

public record DemandStayAction(
        Traveller traveller,
        RoomPackage roomPackage,
        int nights) implements Action {

    @Override
    public void execute(Inn inn) {
        inn.demandStay(traveller, roomPackage, nights);
    }
}
