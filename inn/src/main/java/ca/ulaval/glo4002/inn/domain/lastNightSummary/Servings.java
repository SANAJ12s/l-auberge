package ca.ulaval.glo4002.inn.domain.lastNightSummary;

import java.util.ArrayList;

public class Servings {

    private ArrayList<Serving> servings = new ArrayList<>();

    public void addServing(Serving serving) {
        servings.add(serving);
    }

    public void clearServings() {
        servings.clear();
    }

    public void addAllFrom(Servings other) {
        servings.addAll(other.servings);
    }

    public ArrayList<Serving> getAllServings() {
        return servings;
    }
}
