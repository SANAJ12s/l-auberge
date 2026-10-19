package ca.ulaval.glo4002.inn.interfaces.rest.mappers;

import ca.ulaval.glo4002.inn.domain.rooms.settings.RoomPackage;
import ca.ulaval.glo4002.inn.domain.travellers.ExistanceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.HomeDimension;
import ca.ulaval.glo4002.inn.domain.travellers.Species;
import ca.ulaval.glo4002.inn.domain.travellers.Traveller;
import ca.ulaval.glo4002.inn.domain.travellers.TravellerMassKg;
import ca.ulaval.glo4002.inn.domain.travellers.TravellerName;
import ca.ulaval.glo4002.inn.domain.travellers.actions.DemandStayAction;
import ca.ulaval.glo4002.inn.domain.travellers.stays.Stay;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.request.StayRequest;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.travellers.StayResponse;

public class StayMapper {

    public DemandStayAction toAction(StayRequest stayRequest) {
        Traveller traveller = toTraveller(stayRequest);
        RoomPackage roomPackage = RoomPackage.fromString(stayRequest.roomPackage);
        int stayDuration = stayRequest.nights;
        return new DemandStayAction(traveller, roomPackage, stayDuration);
    }

    private Traveller toTraveller(StayRequest stayRequest) {
        return new Traveller(
                new ExistanceNumber(stayRequest.existenceNumber),
                new TravellerName(stayRequest.travellerName),
                Species.fromString(stayRequest.species),
                new TravellerMassKg(stayRequest.massKg),
                HomeDimension.fromString(stayRequest.homeDimension));
    }

    public StayResponse toResponse(Stay stay) {
        return new StayResponse(
                stay.getStatus() != null
                        ? stay.getStatus().toString()
                        : null,
                stay.getReservedAtNight() != null
                        ? stay.getReservedAtNight().night()
                        : 0,
                stay.getRoomPackage() != null
                        ? stay.getRoomPackage().toString()
                        : null,
                stay.getStayDuration() != null
                        ? stay.getStayDuration().nights()
                        : 0,
                stay.getRoomNumber() != null
                        ? stay.getRoomNumber().roomNumber()
                        : null,
                stay.getFirstNight() != null
                        ? stay.getFirstNight().night()
                        : null,
                stay.getLastNight() != null
                        ? stay.getLastNight().night()
                        : null,
                stay.getRefusalReason() != null
                        ? stay.getRefusalReason().toString()
                        : null,
                stay.getTotalBilledAmount() != null
                        ? stay.getTotalBilledAmount().getAmount()
                        : 0);
    }
}
