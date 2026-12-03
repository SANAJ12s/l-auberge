package ca.ulaval.glo4002.consulate.domain;

import java.util.ArrayList;
import java.util.List;

public class FactArchive {

    private final List<Fact> facts = new ArrayList<>();

    public void addFact(Fact fact) {
        facts.addLast(fact);
    }

    public List<Fact> toList() {
        return List.copyOf(facts);
    }
}
