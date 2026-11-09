package ca.ulaval.glo4002.inn.domain.travellers;

import java.util.List;

import ca.ulaval.glo4002.inn.domain.pantry.FoodType;

public enum Diet {

    OMNIVORE(FoodType.MEAT, FoodType.PLANT),
    CARNIVORE(FoodType.MEAT),
    HERBIVORE(FoodType.PLANT),
    LITHOVORE(FoodType.MINERAL),
    INVALID(FoodType.INVALID);

    private final List<FoodType> foodTypes;

    Diet(FoodType... foodTypes) {
        this.foodTypes = List.of(foodTypes);
    }

    public List<FoodType> getFoodTypes() {
        return foodTypes;
    }
}
