package ca.ulaval.glo4002.inn.interfaces.rest.mappers;

import ca.ulaval.glo4002.inn.domain.rooms.settings.RoomPackage;
import ca.ulaval.glo4002.inn.domain.travellers.Traveller;
import ca.ulaval.glo4002.inn.domain.travellers.actions.StayConfiguration;
import ca.ulaval.glo4002.inn.domain.travellers.stays.Stay;
import ca.ulaval.glo4002.inn.domain.travellers.stays.StayDuration;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.request.StayRequest;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.travellers.StayResponse;

public class StayMapper {

    public Stay toDomain(StayRequest stayRequest) {
        return new Stay(
                RoomPackage.fromString(stayRequest.roomPackage),
                new StayDuration(stayRequest.nights));
    }

    public StayConfiguration toAction(Traveller traveller, Stay stay) {
        return new StayConfiguration(traveller, stay);
    }

    public StayResponse toResponse(Stay stay) {
        return new StayResponse(
                stay.getStatus().toString(),
                stay.getReservation().getReservedAtNight(),
                stay.getRoomPackage().toString(),
                stay.getStayDuration().nights(),
                stay.getRoomNumber() != null
                        ? stay.getRoomNumber().roomNumber()
                        : null,
                stay.getReservation() != null
                        ? stay.getReservation().getFirstNight()
                        : null,
                stay.getReservation() != null
                        ? stay.getReservation().getLastNight()
                        : null,
                stay.getRefusalReason() != null
                        ? stay.getRefusalReason().toString()
                        : null,
                stay.getTotalBilledAmount().totalBilledAmount().getAmount()
        );
    }
}
