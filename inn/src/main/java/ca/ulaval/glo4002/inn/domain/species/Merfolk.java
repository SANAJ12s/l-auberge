package ca.ulaval.glo4002.inn.domain.species;

import ca.ulaval.glo4002.inn.domain.rooms.settings.Requirements;
import ca.ulaval.glo4002.inn.domain.travellers.diet.Diet;

public class Merfolk extends NonMetamorphableSpecies {

    public Merfolk(Requirements requirements, Diet diet) {
        super(requirements, diet);
    }
}
