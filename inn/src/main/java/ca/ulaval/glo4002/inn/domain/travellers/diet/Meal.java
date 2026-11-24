package ca.ulaval.glo4002.inn.domain.travellers.diet;

import java.util.List;

import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.pantry.Portion;

public record Meal(int appetite, Diet diet) {

    public Meal withOneMorePortion() {
        return new Meal(appetite + 1, diet);
    }

    public Meal halved() {
        return new Meal((int) Math.ceil((double) appetite / 2), diet);
    }

    public Meal withDiet(Diet chosenDiet) {
        return new Meal(appetite, chosenDiet);
    }

    public List<Portion> portions() {
        return diet.portionsFor(appetite);
    }

    public int demandFor(FoodType foodType) {
        return portions().stream()
                .filter(portion -> portion.foodType() == foodType)
                .mapToInt(Portion::quantity)
                .sum();
    }
}
