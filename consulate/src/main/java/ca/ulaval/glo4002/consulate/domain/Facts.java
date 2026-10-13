package ca.ulaval.glo4002.consulate.domain;

import java.util.ArrayList;
import java.util.List;

public class Facts extends ArrayList<Fact> {

    public void addFact(Fact fact) {
        this.addLast(fact);
    }
}
