package ca.ulaval.glo4002.consulate.domain;

import ca.ulaval.glo4002.consulate.domain.dimensions.HomeDimension;

public class ArrivalFact extends Fact {

    private String existenceNumber;
    private HomeDimension homeDimension;
    private int massKg;

    public ArrivalFact(String existenceNumber, HomeDimension homeDimension, int massKg) {
        super(FactType.TRAVELLER_ADMITTED);
        this.existenceNumber = existenceNumber;
        this.homeDimension = homeDimension;
        this.massKg = massKg;
    }

    public String getExistenceNumber() {
        return existenceNumber;
    }

    public HomeDimension getHomeDimension() {
        return homeDimension;
    }

    public int getMassKg() {
        return massKg;
    }
}
