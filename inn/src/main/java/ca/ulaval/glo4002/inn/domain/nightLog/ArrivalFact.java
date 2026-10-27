package ca.ulaval.glo4002.inn.domain.nightLog;

import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.HomeDimension;

public class ArrivalFact extends Fact {

    private final HomeDimension homeDimension;
    private final int travellerMassKg;

    public ArrivalFact(ExistenceNumber existenceNumber, HomeDimension homeDimension, int travellerMassKg) {
        super(FactType.TRAVELLER_ADMITTED, existenceNumber);
        this.homeDimension = homeDimension;
        this.travellerMassKg = travellerMassKg;
    }

    public HomeDimension getHomeDimension() {
        return homeDimension;
    }

    public int getTravellerMassKg() {
        return travellerMassKg;
    }
}
