package ca.ulaval.glo4002.inn.domain.lastNightSummary;

import java.util.ArrayList;

import ca.ulaval.glo4002.inn.domain.pantry.ServedMeal;
import ca.ulaval.glo4002.inn.domain.pantry.ServedPortion;
import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;

public class ServingsSummary {

    private ArrayList<Serving> servings = new ArrayList<>();

    public void addServing(Serving serving) {
        servings.add(serving);
    }

    public void record(ExistenceNumber existenceNumber, ServedMeal servedMeal) {
        for (ServedPortion servedPortion : servedMeal.servedPortions()) {
            servings.add(new Serving(existenceNumber, servedPortion.foodType(), servedPortion.required(),
                    servedPortion.received()));
        }
    }

    public void clearServings() {
        servings.clear();
    }

    public void addAllFrom(ServingsSummary other) {
        servings.addAll(other.servings);
    }

    public ArrayList<Serving> getAllServings() {
        return servings;
    }
}
