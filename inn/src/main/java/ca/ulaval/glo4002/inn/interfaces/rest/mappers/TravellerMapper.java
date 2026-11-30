package ca.ulaval.glo4002.inn.interfaces.rest.mappers;

import java.util.List;

import ca.ulaval.glo4002.inn.domain.species.SpeciesType;
import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.Traveller;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.travellers.PresentTravellerResponse;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.travellers.TravellerResponse;
import jakarta.inject.Inject;

public class TravellerMapper {

    private final StayMapper stayMapper;

    @Inject
    public TravellerMapper(StayMapper stayMapper) {
        this.stayMapper = stayMapper;
    }

    public TravellerResponse toResponse(Traveller traveller) {
        return new TravellerResponse(
                traveller.getExistenceNumber().value(),
                traveller.getTravellerName(),
                traveller.getSpeciesType().name(),
                traveller.getTravellerMassKg(),
                traveller.getHomeDimension().toString(),
                traveller.getStayHistory()
                        .getAll()
                        .stream()
                        .map(stayMapper::toResponse)
                        .toList());
    }

    public List<PresentTravellerResponse> toPresentResponse(List<Traveller> travellers) {
        return travellers.stream()
                .map(this::toPresentResponse)
                .toList();
    }

    private PresentTravellerResponse toPresentResponse(Traveller traveller) {
        return new PresentTravellerResponse(
                traveller.getExistenceNumber().value(),
                traveller.getTravellerName(),
                traveller.getSpeciesType().name(),
                traveller.getCurrentRoomNumber().roomNumber(),
                traveller.getLastMealSatisfied(),
                nameOf(traveller.getCurrentForm()),
                valueOf(traveller.getCopiedFrom()));
    }

    private String nameOf(SpeciesType speciesType) {
        return speciesType == null ? null : speciesType.name();
    }

    private String valueOf(ExistenceNumber existenceNumber) {
        return existenceNumber == null ? null : existenceNumber.value();
    }
}
