package ca.ulaval.glo4002.inn.domain.species;

import java.util.List;
import java.util.Map;

import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.pantry.Portion;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Requirements;
import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.diet.Diet;
import ca.ulaval.glo4002.inn.domain.travellers.diet.Meal;

public abstract class NonMetamorphableSpecies implements Species {

    protected Requirements requirements;
    protected Diet diet;
    private final Map<FoodType, Integer> cookingYields;

    public NonMetamorphableSpecies(Requirements requirements, Diet diet, Map<FoodType, Integer> cookingYields) {
        this.requirements = requirements;
        this.diet = diet;
        this.cookingYields = cookingYields;
    }

    public List<Portion> eat(int requiredPortions) {
        return diet.portionsFor(requiredPortions);
    }

    public void transform(NonMetamorphableSpecies transformedForm, ExistenceNumber copiedTravellerName) {
        // todo: problème LSP
    }

    @Override
    public boolean isSuitedTo(Requirements roomRequirements) {
        return requirements.equals(roomRequirements);
    }

    @Override
    public Meal mealFor(int appetite) {
        return new Meal(appetite, diet);
    }

    public boolean produces(FoodType foodType) {
        return cookingYield(foodType) > 0;
    }

    public int cookingYield(FoodType foodType) {
        return cookingYields.get(foodType);
    }
}
