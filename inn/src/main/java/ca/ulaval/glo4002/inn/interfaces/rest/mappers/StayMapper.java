package ca.ulaval.glo4002.inn.interfaces.rest.mappers;

import java.math.BigDecimal;

import ca.ulaval.glo4002.inn.domain.species.SpeciesFactory;
import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.HomeDimension;
import ca.ulaval.glo4002.inn.domain.travellers.TravellerInfo;
import ca.ulaval.glo4002.inn.domain.travellers.actions.RequestStayAction;
import ca.ulaval.glo4002.inn.domain.travellers.stays.RoomPackage;
import ca.ulaval.glo4002.inn.domain.travellers.stays.Stay;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.request.StayRequest;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.travellers.StayResponse;
import jakarta.inject.Inject;

public class StayMapper {

    private final SpeciesFactory speciesFactory;

    @Inject
    public StayMapper(SpeciesFactory speciesFactory) {
        this.speciesFactory = speciesFactory;
    }

    public RequestStayAction toAction(StayRequest stayRequest) {
        TravellerInfo travellerInfo = toTravellerInfo(stayRequest);
        RoomPackage roomPackage = RoomPackage.fromString(stayRequest.roomPackage());
        int stayDuration = stayRequest.nights();
        return new RequestStayAction(travellerInfo, roomPackage, stayDuration, stayRequest.privateRoom());
    }

    public StayResponse toResponse(Stay stay) {
        return new StayResponse(
                stay.getStatus() != null
                        ? stay.getStatus().toString()
                        : null,
                stay.getReservedAtNight(),
                stay.getRoomPackage() != null
                        ? stay.getRoomPackage().toString()
                        : null,
                stay.getStayDuration(),
                stay.getRoomNumber() != null
                        ? stay.getRoomNumber().roomNumber()
                        : null,
                stay.getFirstNight() != null
                        ? stay.getFirstNight()
                        : null,
                stay.getLastNight() != null
                        ? stay.getLastNight()
                        : null,
                stay.getRefusalReason() != null
                        ? stay.getRefusalReason().toString()
                        : null,
                stay.getTotalBilledAmount() != null
                        ? stay.getTotalBilledAmount().getAmount()
                        : BigDecimal.ZERO);
    }

    private TravellerInfo toTravellerInfo(StayRequest stayRequest) {
        return new TravellerInfo(
                new ExistenceNumber(stayRequest.existenceNumber()),
                stayRequest.travellerName(),
                speciesFactory.createSpecies(stayRequest.species()),
                stayRequest.massKg(),
                HomeDimension.fromString(stayRequest.homeDimension()));
    }
}
