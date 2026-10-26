package ca.ulaval.glo4002.consulate.domain;

public class DepartureFact extends Fact {

    private String existenceNumber;

    public DepartureFact(String existenceNumber) {
        super(FactType.TRAVELLER_LEFT);
        this.existenceNumber = existenceNumber;
    }

    public String getExistenceNumber() {
        return existenceNumber;
    }
}
