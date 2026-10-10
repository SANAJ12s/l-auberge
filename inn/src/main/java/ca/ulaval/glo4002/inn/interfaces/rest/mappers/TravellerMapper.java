package ca.ulaval.glo4002.inn.interfaces.rest.mappers;

import ca.ulaval.glo4002.inn.domain.travellers.*;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.StayRequest;

public class TravellerMapper {

    public Traveller toDomain(StayRequest stayRequest) {
        return new Traveller(
                new ExistanceNumber(stayRequest.existenceNumber),
                new TravellerName(stayRequest.travellerName),
                Species.fromString(stayRequest.species),
                new TravellerMassKg(stayRequest.massKg),
                HomeDimension.fromString(stayRequest.homeDimension));
    }
}
