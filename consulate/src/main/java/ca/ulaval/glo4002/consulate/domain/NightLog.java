package ca.ulaval.glo4002.consulate.domain;

public class NightLog {

    private int night;
    private Facts facts;

    public NightLog(int night, Facts facts) {
        this.night = night;
        this.facts = facts;
    }

    public int getNight() {
        return night;
    }

    public Facts getFacts() {
        return facts;
    }
}
