package ca.ulaval.glo4002.inn.domain.nightLog;

import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.HomeDimension;
import ca.ulaval.glo4002.inn.domain.travellers.Species;

public class ArrivalFact extends Fact {

    private final HomeDimension homeDimension;
    private final Species species;
    private final int travellerMassKg;

    public ArrivalFact(
            ExistenceNumber existenceNumber, HomeDimension homeDimension, Species species, int travellerMassKg) {
        super(FactType.TRAVELLER_ADMITTED, existenceNumber);
        this.homeDimension = homeDimension;
        this.species = species;
        this.travellerMassKg = travellerMassKg;
    }

    public HomeDimension getHomeDimension() {
        return homeDimension;
    }

    public Species getSpecies() {
        return species;
    }

    public int getTravellerMassKg() {
        return travellerMassKg;
    }
}
