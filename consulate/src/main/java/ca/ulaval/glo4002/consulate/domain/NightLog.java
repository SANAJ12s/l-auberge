package ca.ulaval.glo4002.consulate.domain;

import java.util.List;

public class NightLog {

    private final int night;
    private final List<Fact> facts;

    public NightLog(int night, FactArchive factArchive) {
        this.night = night;
        this.facts = factArchive.toList();
    }

    public int getNight() {
        return night;
    }

    public List<Fact> getFacts() {
        return facts;
    }
}
