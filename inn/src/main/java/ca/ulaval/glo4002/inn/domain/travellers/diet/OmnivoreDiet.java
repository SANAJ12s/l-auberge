package ca.ulaval.glo4002.inn.domain.travellers.diet;

import java.util.List;

import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.pantry.Portion;

public record OmnivoreDiet() implements Diet {

    @Override
    public DietType type() {
        return DietType.OMNIVORE;
    }

    @Override
    public List<Portion> portionsFor(int appetite) {
        int portionsOfEach = calculatePortionsForEachFoodType(appetite);

        return List.of(new Portion(FoodType.PLANT, portionsOfEach), new Portion(FoodType.MEAT, portionsOfEach));
    }

    private int calculatePortionsForEachFoodType(int appetite) {
        return (int) Math.ceil((double) appetite / 2);
    }
}
