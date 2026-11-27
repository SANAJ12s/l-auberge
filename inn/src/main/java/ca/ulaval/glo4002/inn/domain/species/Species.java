package ca.ulaval.glo4002.inn.domain.species;

import java.util.List;

import ca.ulaval.glo4002.inn.domain.pantry.Portion;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Requirements;
import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.diet.Meal;

public interface Species {

    List<Portion> eat(int requiredPortions);

    void transform(NonMetamorphableSpecies transformedForm, ExistenceNumber copiedTravellerName);

    boolean isSuitedTo(Requirements roomRequirements);

    Meal mealFor(int appetite);

    SpeciesType type();
}
