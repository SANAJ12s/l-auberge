package ca.ulaval.glo4002.consulate.interfaces.rest.mappers;

import ca.ulaval.glo4002.consulate.domain.ArrivalFact;
import ca.ulaval.glo4002.consulate.domain.DepartureFact;
import ca.ulaval.glo4002.consulate.domain.Fact;
import ca.ulaval.glo4002.consulate.domain.dimensions.Dimension;
import ca.ulaval.glo4002.consulate.interfaces.rest.dto.request.FactItemRequest;

public class FactMapper {

    public Fact toDomain(FactItemRequest request) {
        if (request.type.equals("TRAVELLER_ADMITTED")) {
            return new ArrivalFact(request.existenceNumber, Dimension.fromString(request.dimension),
                    request.massKg);
        } else if (request.type.equals("TRAVELLER_LEFT")) {
            return new DepartureFact(request.existenceNumber);
        }
        return null;
    }
}
