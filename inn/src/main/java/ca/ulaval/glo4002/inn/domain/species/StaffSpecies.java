package ca.ulaval.glo4002.inn.domain.species;

import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Requirements;

public interface StaffSpecies {

    SpeciesType type();

    boolean isSuitedTo(Requirements roomRequirements);

    CookingYields cookingYields();

    boolean produces(FoodType foodType);

    int cookingYield(FoodType foodType);
}
