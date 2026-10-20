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

    public TravellerInfo toDomain(StayRequest stayRequest) {
        return new TravellerInfo(
                stayRequest.existenceNumber,
                stayRequest.travellerName,
                stayRequest.species,
                stayRequest.massKg,
                stayRequest.homeDimension);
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
