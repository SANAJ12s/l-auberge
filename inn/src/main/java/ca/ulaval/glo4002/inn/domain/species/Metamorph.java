package ca.ulaval.glo4002.inn.domain.species;

import java.util.List;

import ca.ulaval.glo4002.inn.domain.pantry.Portion;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Requirements;
import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.diet.Diet;
import ca.ulaval.glo4002.inn.domain.travellers.diet.Meal;

public class Metamorph implements Species {

    private final Requirements requirements;
    private final Diet diet;
    private Species currentForm;
    private ExistenceNumber copiedForm;
    private boolean isMetamorphed;

    public Metamorph(Requirements requirements, Diet diet) {
        this.requirements = requirements;
        this.diet = diet;
        this.currentForm = this;
        this.copiedForm = null;
        this.isMetamorphed = false;
    }

    public List<Portion> eat(int requiredPortions) {
        return List.of(); // todo
    }

    public void transform(NonMetamorphableSpecies transformedForm, ExistenceNumber copiedTravellerName) {
        if (transformedForm != null) {
            isMetamorphed = true;
            currentForm = transformedForm;
            copiedForm = copiedTravellerName;
        } else {
            isMetamorphed = false;
            currentForm = this;
            copiedForm = null;
        }
    }

    @Override
    public boolean isSuitedTo(Requirements roomRequirements) {
        if (isMetamorphed) {
            return currentForm.isSuitedTo(roomRequirements);
        } else {
            return requirements.equals(roomRequirements);
        }
    }

    @Override
    public Meal mealFor(int appetite) {
        if (isMetamorphed) {
            return currentForm.mealFor(appetite);
        } else {
            return new Meal(appetite, diet);
        }
    }

    @Override
    public SpeciesType type() {
        return SpeciesType.METAMORPH;
    }
}
