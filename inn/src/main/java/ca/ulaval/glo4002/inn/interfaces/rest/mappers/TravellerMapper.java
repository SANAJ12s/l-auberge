package ca.ulaval.glo4002.inn.interfaces.rest.mappers;

import ca.ulaval.glo4002.inn.domain.travellers.*;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.request.StayRequest;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.travellers.TravellerResponse;
import jakarta.inject.Inject;

public class TravellerMapper {

    private final StayMapper stayMapper;

    @Inject
    public TravellerMapper(StayMapper stayMapper) {
        this.stayMapper = stayMapper;
    }

    public Traveller toDomain(StayRequest stayRequest) {
        return new Traveller(
                new ExistanceNumber(stayRequest.existenceNumber),
                new TravellerName(stayRequest.travellerName),
                Species.fromString(stayRequest.species),
                new TravellerMassKg(stayRequest.massKg),
                HomeDimension.fromString(stayRequest.homeDimension));
    }

    public TravellerResponse toResponse(Traveller traveller) {
        return new TravellerResponse(
                traveller.getExistanceNumber().existanceNumber(),
                traveller.getTravellerName().travellerName(),
                traveller.getSpecies().toString(),
                traveller.getTravellerMassKg().massKg(),
                traveller.getHomeDimension().toString(),
                traveller.getStays()
                        .stream()
                        .map(stayMapper::toResponse)
                        .toList());
    }
}
