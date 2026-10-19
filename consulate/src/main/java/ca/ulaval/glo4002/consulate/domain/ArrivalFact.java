package ca.ulaval.glo4002.consulate.domain;

public class ArrivalFact extends Fact {

    private String existenceNumer;
    private HomeDimension homeDimension;
    private int massKg;

    public ArrivalFact(String existenceNumer, HomeDimension homeDimension, int massKg) {
        super(FactType.TRAVELLER_ADMITTED);
        this.existenceNumer = existenceNumer;
        this.homeDimension = homeDimension;
        this.massKg = massKg;
    }
}
