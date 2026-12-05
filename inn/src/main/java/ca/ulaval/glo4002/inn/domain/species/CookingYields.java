package ca.ulaval.glo4002.inn.domain.species;

import ca.ulaval.glo4002.inn.domain.pantry.FoodType;

public record CookingYields(int plant, int meat, int mineral) {

    public int yieldOf(FoodType foodType) {
        return switch (foodType) {
            case PLANT -> plant;
            case MEAT -> meat;
            case MINERAL -> mineral;
        };
    }

    public boolean produces(FoodType foodType) {
        return yieldOf(foodType) > 0;
    }
}
