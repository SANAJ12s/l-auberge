package ca.ulaval.glo4002.inn.domain.nightLog;

import java.util.ArrayList;

public class Facts {

    private ArrayList<Fact> facts = new ArrayList<>();

    public void addFact(Fact fact) {
        facts.add(fact);
    }

    public ArrayList<Fact> getAllFacts() {
        return facts;
    }
}
