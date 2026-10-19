package ca.ulaval.glo4002.inn.domain.nightLog;

import ca.ulaval.glo4002.inn.domain.travellers.ExistanceNumber;

public class DepartureFact extends Fact {

    public DepartureFact(ExistanceNumber existanceNumber) {
        super(FactType.TRAVELLER_LEFT, existanceNumber);
    }
}
