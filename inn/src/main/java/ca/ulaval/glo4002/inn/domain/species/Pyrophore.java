package ca.ulaval.glo4002.inn.domain.species;

import ca.ulaval.glo4002.inn.domain.rooms.settings.Requirements;
import ca.ulaval.glo4002.inn.domain.travellers.diet.Diet;

public class Pyrophore extends NonMetamorphableSpecies {

    public Pyrophore(Requirements requirements, Diet diet) {
        super(requirements, diet);
    }
}
