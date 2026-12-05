package ca.ulaval.glo4002.inn.infrastructure.consulate;

import ca.ulaval.glo4002.inn.domain.nightLog.ArrivalFact;
import ca.ulaval.glo4002.inn.domain.nightLog.Fact;
import ca.ulaval.glo4002.inn.domain.species.SpeciesType;
import ca.ulaval.glo4002.inn.infrastructure.consulate.dto.FactItemRequest;

public class FactMapper {

    public FactItemRequest toRequest(Fact fact) {
        String type = fact.getFactType().name();
        String existenceNumber = fact.getExistenceNumber().value();
        if (fact instanceof ArrivalFact arrivalFact) {
            SpeciesType species = arrivalFact.getSpeciesType();
            SpeciesType consulateSpecies = species == SpeciesType.METAMORPH ? SpeciesType.QUIDAM : species;
            return new FactItemRequest(type, existenceNumber, arrivalFact.getHomeDimension().name(),
                    arrivalFact.getTravellerMassKg(), consulateSpecies.name());
        }
        return new FactItemRequest(type, existenceNumber, null, null, null);
    }
}
