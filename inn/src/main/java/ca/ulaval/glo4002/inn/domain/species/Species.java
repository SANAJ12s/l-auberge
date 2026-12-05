package ca.ulaval.glo4002.inn.domain.species;

import ca.ulaval.glo4002.inn.domain.rooms.settings.Requirements;
import ca.ulaval.glo4002.inn.domain.travellers.diet.Diet;
import ca.ulaval.glo4002.inn.domain.travellers.diet.Meal;

public abstract class Species {

    private final Requirements requirements;
    private final Diet diet;

    protected Species(Requirements requirements, Diet diet) {
        this.requirements = requirements;
        this.diet = diet;
    }

    protected Species(Species other) {
        this(other.requirements, other.diet);
    }

    public abstract SpeciesType type();

    public Species copy() {
        return this;
    }

    public boolean isSuitedTo(Requirements roomRequirements) {
        return requirements.equals(roomRequirements);
    }

    public Meal mealFor(int appetite) {
        return new Meal(appetite, diet);
    }
}
