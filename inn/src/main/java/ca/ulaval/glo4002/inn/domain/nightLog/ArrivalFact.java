package ca.ulaval.glo4002.inn.domain.nightLog;

import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.HomeDimension;
import ca.ulaval.glo4002.inn.domain.travellers.Species;

public class ArrivalFact extends Fact {

    private final HomeDimension homeDimension;
    private final int travellerMassKg;
    private final Species species;

    public ArrivalFact(ExistenceNumber existenceNumber, HomeDimension homeDimension, int travellerMassKg,
            Species species) {
        super(FactType.TRAVELLER_ADMITTED, existenceNumber);
        this.homeDimension = homeDimension;
        this.travellerMassKg = travellerMassKg;
        this.species = species;
    }

    public HomeDimension getHomeDimension() {
        return homeDimension;
    }

    public int getTravellerMassKg() {
        return travellerMassKg;
    }

    public Species getSpecies() {
        return species;
    }
}
