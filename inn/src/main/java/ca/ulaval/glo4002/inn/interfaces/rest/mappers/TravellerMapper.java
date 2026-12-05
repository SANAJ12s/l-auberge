package ca.ulaval.glo4002.inn.interfaces.rest.mappers;

import java.util.List;
import java.util.Map;

import ca.ulaval.glo4002.inn.domain.species.Metamorph;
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

    public List<PresentTravellerResponse> toPresentResponse(List<Traveller> travellers,
            Map<Traveller, Metamorph> metamorphs) {
        return travellers.stream()
                .map(traveller -> toPresentResponse(traveller, metamorphs.get(traveller)))
                .toList();
    }

    private PresentTravellerResponse toPresentResponse(Traveller traveller, Metamorph metamorph) {
        return new PresentTravellerResponse(
                traveller.getExistenceNumber().value(),
                traveller.getTravellerName(),
                traveller.getSpeciesType().name(),
                traveller.getCurrentRoomNumber().roomNumber(),
                traveller.getLastMealSatisfied(),
                metamorph == null ? null : metamorph.currentForm().name(),
                metamorph == null ? null : valueOf(metamorph.copiedFrom()));
    }

    private String valueOf(ExistenceNumber existenceNumber) {
        return existenceNumber == null ? null : existenceNumber.value();
    }
}
