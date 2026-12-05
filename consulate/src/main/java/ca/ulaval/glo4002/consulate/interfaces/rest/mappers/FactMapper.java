package ca.ulaval.glo4002.consulate.interfaces.rest.mappers;

import ca.ulaval.glo4002.consulate.domain.ArrivalFact;
import ca.ulaval.glo4002.consulate.domain.DepartureFact;
import ca.ulaval.glo4002.consulate.domain.Fact;
import ca.ulaval.glo4002.consulate.domain.FactType;
import ca.ulaval.glo4002.consulate.domain.dimensions.HomeDimension;
import ca.ulaval.glo4002.consulate.domain.species.SpeciesFactory;
import ca.ulaval.glo4002.consulate.interfaces.rest.dto.request.FactItemRequest;

public class FactMapper {

    private final SpeciesFactory speciesFactory = new SpeciesFactory();

    public Fact toDomain(FactItemRequest request) {
        return switch (FactType.valueOf(request.type())) {
            case TRAVELLER_ADMITTED -> new ArrivalFact(request.existenceNumber(),
                    HomeDimension.fromString(request.dimension()), request.massKg(),
                    speciesFactory.createSpecies(request.species()));
            case TRAVELLER_LEFT -> new DepartureFact(request.existenceNumber());
        };
    }
}
