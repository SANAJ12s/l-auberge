package ca.ulaval.glo4002.inn.domain.nightLog;

import ca.ulaval.glo4002.inn.domain.species.SpeciesType;
import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.HomeDimension;

public class ArrivalFact extends Fact {

    private final HomeDimension homeDimension;
    private final int travellerMassKg;
    private final SpeciesType speciesType;

    public ArrivalFact(ExistenceNumber existenceNumber, HomeDimension homeDimension, int travellerMassKg,
            SpeciesType speciesType) {
        super(FactType.TRAVELLER_ADMITTED, existenceNumber);
        this.homeDimension = homeDimension;
        this.travellerMassKg = travellerMassKg;
        this.speciesType = speciesType;
    }

    public HomeDimension getHomeDimension() {
        return homeDimension;
    }

    public int getTravellerMassKg() {
        return travellerMassKg;
    }

    public SpeciesType getSpeciesType() {
        return speciesType;
    }
}
