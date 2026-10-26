package ca.ulaval.glo4002.inn.infrastructure.consulate;

import ca.ulaval.glo4002.inn.domain.nightLog.ArrivalFact;
import ca.ulaval.glo4002.inn.domain.nightLog.Fact;
import ca.ulaval.glo4002.inn.infrastructure.consulate.dto.FactItemRequest;

public class FactMapper {

    public FactItemRequest toRequest(Fact fact) {
        String type = fact.getFactType().name();
        String existenceNumber = fact.getExistanceNumber().existanceNumber();
        if (fact instanceof ArrivalFact arrivalFact) {
            return new FactItemRequest(type, existenceNumber, arrivalFact.getHomeDimension().name(),
                    arrivalFact.getTravellerMassKg().massKg());
        }
        return new FactItemRequest(type, existenceNumber, null, null);
    }
}
