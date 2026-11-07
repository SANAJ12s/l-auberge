package ca.ulaval.glo4002.inn.domain.nightLog;

import java.util.ArrayList;
import java.util.List;

public class FactLog {

    private final List<Fact> facts = new ArrayList<>();

    public void addFact(Fact fact) {
        facts.add(fact);
    }

    public List<Fact> getAll() {
        return List.copyOf(facts);
    }
}
