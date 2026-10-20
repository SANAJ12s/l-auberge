package ca.ulaval.glo4002.inn.interfaces.rest.mappers;

import ca.ulaval.glo4002.inn.domain.rooms.settings.RoomPackage;
import ca.ulaval.glo4002.inn.domain.travellers.Traveller;
import ca.ulaval.glo4002.inn.domain.travellers.TravellerInfo;
import ca.ulaval.glo4002.inn.domain.travellers.actions.RequestStayAction;
import ca.ulaval.glo4002.inn.domain.travellers.stays.Stay;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.request.StayRequest;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.travellers.StayResponse;
import jakarta.inject.Inject;

public class StayMapper {

    private final TravellerMapper travellerMapper;

    @Inject
    public StayMapper(TravellerMapper travellerMapper) {
        this.travellerMapper = travellerMapper;
    }

    public RequestStayAction toAction(StayRequest stayRequest) {
        TravellerInfo travellerInfo = travellerMapper.toDomain(stayRequest);
        RoomPackage roomPackage = RoomPackage.fromString(stayRequest.roomPackage);
        int stayDuration = stayRequest.nights;
        return new RequestStayAction(travellerInfo, roomPackage, stayDuration);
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
