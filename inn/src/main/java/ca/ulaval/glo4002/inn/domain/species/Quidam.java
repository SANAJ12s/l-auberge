package ca.ulaval.glo4002.inn.domain.species;

import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Atmosphere;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Gravity;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Requirements;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Temperature;
import ca.ulaval.glo4002.inn.domain.travellers.diet.OmnivoreDiet;

public class Quidam extends Species implements StaffSpecies {

    public Quidam() {
        super(new Requirements(Atmosphere.STANDARD, Gravity.NORMAL, Temperature.TEMPERATE), new OmnivoreDiet());
    }

    @Override
    public SpeciesType type() {
        return SpeciesType.QUIDAM;
    }

    @Override
    public CookingYields cookingYields() {
        return new CookingYields(6, 6, 2);
    }

    @Override
    public boolean produces(FoodType foodType) {
        return cookingYields().produces(foodType);
    }

    @Override
    public int cookingYield(FoodType foodType) {
        return cookingYields().yieldOf(foodType);
    }
}
