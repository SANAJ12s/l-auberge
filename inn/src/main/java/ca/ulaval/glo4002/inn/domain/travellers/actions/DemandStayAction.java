package ca.ulaval.glo4002.inn.domain.travellers.actions;

import ca.ulaval.glo4002.inn.domain.Action;
import ca.ulaval.glo4002.inn.domain.ActionContext;
import ca.ulaval.glo4002.inn.domain.rooms.Room;
import ca.ulaval.glo4002.inn.domain.rooms.RoomNumber;
import ca.ulaval.glo4002.inn.domain.rooms.Rooms;
import ca.ulaval.glo4002.inn.domain.rooms.settings.RoomPackage;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Status;
import ca.ulaval.glo4002.inn.domain.travellers.Traveller;
import ca.ulaval.glo4002.inn.domain.travellers.stays.*;


public record DemandStayAction(Traveller traveller, RoomPackage roomPackage, int nights) implements Action {
    @Override
    public void execute(ActionContext context) {
        if (!isValid()){
            return;
        }

        Traveller foundOrCreatedTraveller = context.travellers().findOrCreateTraveller(traveller);

        Rooms rooms = context.rooms();
        Room room  = rooms.findSuitableRoom(traveller.getSpecies());
        ReservedAtNight reservedAtNight = new ReservedAtNight(context.night());
        StayDuration stayDuration = new StayDuration(nights);

        RoomNumber roomNumber = null;
        RefusalReason refusalReason = null;
        Status status = Status.BOOKED;

        if (room == null) {
            refusalReason = RefusalReason.NO_COMPATIBLE_ROOM;
            status = Status.REFUSED;
        }
        else if (foundOrCreatedTraveller.hasAlreadyBookedAStay()){
            refusalReason = RefusalReason.ALREADY_STAYING;
            status = Status.REFUSED;
        } else {
            roomNumber = room.getRoomNumber();
        }

        Stay stay = new Stay(status, reservedAtNight, roomPackage, stayDuration, roomNumber, refusalReason);
        foundOrCreatedTraveller.addStay(stay);
    }

    private boolean isValid() {
        return nights < 1;
    }

}
