package ca.ulaval.glo4002.inn.domain.travellers.actions;

import ca.ulaval.glo4002.inn.domain.Action;
import ca.ulaval.glo4002.inn.domain.Inn;
import ca.ulaval.glo4002.inn.domain.travellers.TravellerInfo;
import ca.ulaval.glo4002.inn.domain.travellers.stays.RoomPackage;

public record RequestStayAction(
        TravellerInfo travellerInfo,
        RoomPackage roomPackage,
        int nights,
        boolean privateRoom) implements Action {

    public RequestStayAction(TravellerInfo travellerInfo, RoomPackage roomPackage, int nights) {
        this(travellerInfo, roomPackage, nights, false);
    }

    @Override
    public void execute(Inn inn) {
        inn.requestAStay(travellerInfo, roomPackage, nights, privateRoom);
    }
}
