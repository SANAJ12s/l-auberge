package ca.ulaval.glo4002.inn.domain.nightLog;

import ca.ulaval.glo4002.inn.domain.travellers.ExistanceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.HomeDimension;
import ca.ulaval.glo4002.inn.domain.travellers.TravellerMassKg;

public class ArrivalFact extends Fact {

    private final HomeDimension homeDimension;
    private final TravellerMassKg travellerMassKg;

    public ArrivalFact(ExistanceNumber existanceNumber, HomeDimension homeDimension, TravellerMassKg travellerMassKg) {
        super(FactType.TRAVELLER_ADMITTED, existanceNumber);
        this.homeDimension = homeDimension;
        this.travellerMassKg = travellerMassKg;
    }

    public HomeDimension getHomeDimension() {
        return homeDimension;
    }

    public TravellerMassKg getTravellerMassKg() {
        return travellerMassKg;
    }
}
