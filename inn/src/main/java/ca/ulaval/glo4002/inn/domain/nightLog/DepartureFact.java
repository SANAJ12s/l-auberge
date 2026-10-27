package ca.ulaval.glo4002.inn.domain.nightLog;

import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;

public class DepartureFact extends Fact {

    public DepartureFact(ExistenceNumber existenceNumber) {
        super(FactType.TRAVELLER_LEFT, existenceNumber);
    }
}
