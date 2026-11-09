package ca.ulaval.glo4002.consulate.domain;

public abstract class Fact {

    private final FactType factType;

    public Fact(FactType factType) {
        this.factType = factType;
    }

    public FactType getFactType() {
        return factType;
    }
}
