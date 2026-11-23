package ca.ulaval.glo4002.inn.domain.species;

import java.util.List;

import ca.ulaval.glo4002.inn.domain.pantry.Portion;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Requirements;
import ca.ulaval.glo4002.inn.domain.travellers.diet.Diet;

public abstract class NonMetamorphableSpecies implements Species {

    protected Requirements requirements;
    protected Diet diet;

    public NonMetamorphableSpecies(Requirements requirements, Diet diet) {
        this.requirements = requirements;
        this.diet = diet;
    }

    public List<Portion> eat(int requiredPortions) {
        return diet.portionsFor(requiredPortions);
    }

    public Species transform() {
        return null;
    }
}
