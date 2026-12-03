package ca.ulaval.glo4002.inn.domain.species;

import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Atmosphere;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Gravity;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Requirements;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Temperature;
import ca.ulaval.glo4002.inn.domain.travellers.diet.LithovoreDiet;

public class Menhir extends Species implements StaffSpecies {

    public Menhir() {
        super(new Requirements(Atmosphere.STANDARD, Gravity.HEAVY, Temperature.COLD), new LithovoreDiet());
    }

    @Override
    public SpeciesType type() {
        return SpeciesType.MENHIR;
    }

    @Override
    public CookingYields cookingYields() {
        return new CookingYields(0, 2, 12);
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
