package ca.ulaval.glo4002.inn.domain.travellers.actions;

import ca.ulaval.glo4002.inn.domain.Action;
import ca.ulaval.glo4002.inn.domain.Inn;
import ca.ulaval.glo4002.inn.domain.rooms.settings.RoomPackage;
import ca.ulaval.glo4002.inn.domain.travellers.Traveller;
import ca.ulaval.glo4002.inn.domain.travellers.TravellerInfo;

public record RequestStayAction(
        TravellerInfo travellerInfo,
        RoomPackage roomPackage,
        int nights) implements Action {

    @Override
    public void execute(Inn inn) {
        inn.requestAStay(travellerInfo, roomPackage, nights);
    }
}
