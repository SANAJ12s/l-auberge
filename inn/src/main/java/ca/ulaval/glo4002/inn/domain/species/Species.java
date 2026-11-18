package ca.ulaval.glo4002.inn.domain.species;

import ca.ulaval.glo4002.inn.domain.rooms.settings.Requirements;
import ca.ulaval.glo4002.inn.domain.travellers.diet.Diet;
import ca.ulaval.glo4002.inn.domain.travellers.diet.PortionWidthdrawal;

import java.util.List;

public abstract class Species {

    protected final Requirements requirements;
    protected final Diet diet;

    public Species(Requirements requirements, Diet diet) {
        this.requirements = requirements;
        this.diet = diet;
    }

    protected List<PortionWidthdrawal> eat(int requiredPortions) {
        return diet.consume(requiredPortions);
    }
}
