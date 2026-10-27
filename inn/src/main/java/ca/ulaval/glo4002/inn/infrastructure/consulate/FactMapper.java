package ca.ulaval.glo4002.inn.infrastructure.consulate;

import ca.ulaval.glo4002.inn.domain.nightLog.ArrivalFact;
import ca.ulaval.glo4002.inn.domain.nightLog.Fact;
import ca.ulaval.glo4002.inn.domain.travellers.Species;
import ca.ulaval.glo4002.inn.infrastructure.consulate.dto.FactItemRequest;

public class FactMapper {

    private static final String MERFOLK_API_VALUE = "MERFOLK";

    public FactItemRequest toRequest(Fact fact) {
        String type = fact.getFactType().name();
        String existenceNumber = fact.getExistenceNumber().value();
        if (fact instanceof ArrivalFact arrivalFact) {
            return new FactItemRequest(type, existenceNumber, arrivalFact.getHomeDimension().name(),
                    toApiValue(arrivalFact.getSpecies()),
                    arrivalFact.getTravellerMassKg());
        }
        return new FactItemRequest(type, existenceNumber, null, null, null);
    }

    private String toApiValue(Species species) {
        if (species == Species.ONDIN) {
            return MERFOLK_API_VALUE;
        }
        return species.name();
    }
}
