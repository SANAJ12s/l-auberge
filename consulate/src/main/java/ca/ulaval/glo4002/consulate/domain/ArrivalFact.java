package ca.ulaval.glo4002.consulate.domain;

import ca.ulaval.glo4002.consulate.domain.dimensions.HomeDimension;

public class ArrivalFact extends Fact {

    private String existenceNumber;
    private HomeDimension homeDimension;
    private int massKg;
    private Species species;

    public ArrivalFact(String existenceNumber, HomeDimension homeDimension, int massKg, Species species) {
        super(FactType.TRAVELLER_ADMITTED);
        this.existenceNumber = existenceNumber;
        this.homeDimension = homeDimension;
        this.massKg = massKg;
        this.species = species;
    }

    public String getExistenceNumber() {
        return existenceNumber;
    }

    public HomeDimension getHomeDimension() {
        return homeDimension;
    }

    public Species getSpecies() {
        return species;
    }

    public int getMassKg() {
        return massKg;
    }
}
