package ca.ulaval.glo4002.consulate.domain;

import ca.ulaval.glo4002.consulate.domain.dimensions.Dimension;

public class ArrivalFact extends Fact {

    private String existenceNumber;
    private Dimension dimension;
    private int massKg;

    public ArrivalFact(String existenceNumber, Dimension dimension, int massKg) {
        super(FactType.TRAVELLER_ADMITTED);
        this.existenceNumber = existenceNumber;
        this.dimension = dimension;
        this.massKg = massKg;
    }

    public String getExistenceNumber() {
        return existenceNumber;
    }

    public Dimension getDimension() {
        return dimension;
    }

    public int getMassKg() {
        return massKg;
    }
}
