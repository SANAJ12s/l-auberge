package ca.ulaval.glo4002.inn.domain.nightLog;

import ca.ulaval.glo4002.inn.domain.travellers.ExistanceNumber;

public abstract class Fact {

    private final FactType factType;
    private final ExistanceNumber existanceNumber;

    protected Fact(FactType factType, ExistanceNumber existanceNumber) {
        this.factType = factType;
        this.existanceNumber = existanceNumber;
    }

    public FactType getFactType() {
        return factType;
    }

    public ExistanceNumber getExistanceNumber() {
        return existanceNumber;
    }
}
