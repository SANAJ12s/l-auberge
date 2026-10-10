package ca.ulaval.glo4002.inn.interfaces.rest.mappers;

import ca.ulaval.glo4002.inn.domain.rooms.settings.RoomPackage;
import ca.ulaval.glo4002.inn.domain.travellers.stays.Stay;
import ca.ulaval.glo4002.inn.domain.travellers.stays.StayDuration;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.StayRequest;

public class StayMapper {

    public Stay toDomain(StayRequest stayRequest) {
        return new Stay(
                RoomPackage.fromString(stayRequest.roomPackage),
                new StayDuration(stayRequest.nights));
    }
}
