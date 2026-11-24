package ca.ulaval.glo4002.inn.domain.species;

import java.util.Map;

import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Requirements;
import ca.ulaval.glo4002.inn.domain.travellers.diet.Diet;

public class Plantagenet extends NonMetamorphableSpecies {

    public Plantagenet(Requirements requirements, Diet diet, Map<FoodType, Integer> cookingYields) {
        super(requirements, diet, cookingYields);
    }

    @Override
    public SpeciesType type() {
        return SpeciesType.PLANTAGENET;
    }
}
