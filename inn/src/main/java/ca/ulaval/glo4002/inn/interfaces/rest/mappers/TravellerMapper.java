package ca.ulaval.glo4002.inn.interfaces.rest.mappers;

import ca.ulaval.glo4002.inn.domain.travellers.*;
import ca.ulaval.glo4002.inn.domain.travellers.actions.TravellerConfiguration;
import ca.ulaval.glo4002.inn.domain.travellers.stays.Stay;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.request.StayRequest;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.travellers.TravellerResponse;

public class TravellerMapper {

    public Traveller toDomain(StayRequest stayRequest) {
        return new Traveller(
                new ExistanceNumber(stayRequest.existenceNumber),
                new TravellerName(stayRequest.travellerName),
                Species.fromString(stayRequest.species),
                new TravellerMassKg(stayRequest.massKg),
                HomeDimension.fromString(stayRequest.homeDimension));
    }

    public TravellerConfiguration toAction(Traveller traveller, Stay stay) {
        return new TravellerConfiguration(traveller, stay);
    }

    public TravellerResponse toResponse(Traveller traveller) {
        return new TravellerResponse(
                traveller.getExistanceNumber().existanceNumber(),
                traveller.getTravellerName().travellerName(),
                traveller.getSpecies().toString(),
                traveller.getTravellerMassKg().massKg(),
                traveller.getHomeDimension().toString(),
                traveller.getStays().stream()
                        .map(stay -> new StayMapper().toResponse(stay))
                        .toList()
        );
    }


}
