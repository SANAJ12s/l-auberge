package ca.ulaval.glo4002.consulate.domain;

import ca.ulaval.glo4002.consulate.domain.files.PassageFileArchive;

public abstract class Fact {

    private final FactType factType;
    private final String existenceNumber;

    protected Fact(FactType factType, String existenceNumber) {
        this.factType = factType;
        this.existenceNumber = existenceNumber;
    }

    public FactType getFactType() {
        return factType;
    }

    public String getExistenceNumber() {
        return existenceNumber;
    }

    public abstract void applyTo(PassageFileArchive passageFileArchive, int currentHearing);
}
