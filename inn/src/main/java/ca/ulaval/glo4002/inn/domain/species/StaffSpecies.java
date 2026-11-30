package ca.ulaval.glo4002.inn.domain.species;

import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Requirements;

public record StaffSpecies(SpeciesType type, Requirements requirements, CookingYields cookingYields) {

    public boolean isSuitedTo(Requirements roomRequirements) {
        return requirements.equals(roomRequirements);
    }

    public boolean produces(FoodType foodType) {
        return cookingYields.produces(foodType);
    }

    public int cookingYield(FoodType foodType) {
        return cookingYields.yieldOf(foodType);
    }
}
