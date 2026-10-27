package ca.ulaval.glo4002.inn.domain.nightLog;

import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;

public abstract class Fact {

    private final FactType factType;
    private final ExistenceNumber existenceNumber;

    protected Fact(FactType factType, ExistenceNumber existenceNumber) {
        this.factType = factType;
        this.existenceNumber = existenceNumber;
    }

    public FactType getFactType() {
        return factType;
    }

    public ExistenceNumber getExistenceNumber() {
        return existenceNumber;
    }
}
