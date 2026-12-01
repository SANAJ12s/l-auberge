package ca.ulaval.glo4002.inn.domain.species;

import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Atmosphere;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Gravity;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Requirements;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Temperature;
import ca.ulaval.glo4002.inn.domain.travellers.diet.HerbivoreDiet;

public class Plantagenet extends Species implements StaffSpecies {

    public Plantagenet() {
        super(new Requirements(Atmosphere.HUMID, Gravity.NORMAL, Temperature.HOT), new HerbivoreDiet());
    }

    @Override
    public SpeciesType type() {
        return SpeciesType.PLANTAGENET;
    }

    @Override
    public CookingYields cookingYields() {
        return new CookingYields(10, 0, 2);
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
