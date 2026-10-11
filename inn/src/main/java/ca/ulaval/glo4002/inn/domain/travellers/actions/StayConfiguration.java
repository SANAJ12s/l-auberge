package ca.ulaval.glo4002.inn.domain.travellers.actions;

import ca.ulaval.glo4002.inn.domain.Action;
import ca.ulaval.glo4002.inn.domain.ActionContext;
import ca.ulaval.glo4002.inn.domain.rooms.Room;
import ca.ulaval.glo4002.inn.domain.rooms.Rooms;
import ca.ulaval.glo4002.inn.domain.travellers.Traveller;
import ca.ulaval.glo4002.inn.domain.travellers.stays.Stay;


public record StayConfiguration(Traveller traveller, Stay stay) implements Action {

    @Override
    public void execute(ActionContext context) {
//        Rooms rooms = context.rooms();
//        Room room = rooms.findSuitableRoom();
//        stay.reserveRoom(room, context.night());
//        // TODO affect a room with the stay to put in Stay (maybe also add occupant in
//        // here)
    }
}
