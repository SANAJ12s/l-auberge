package ca.ulaval.glo4002.inn.domain.species;

import java.util.List;

import ca.ulaval.glo4002.inn.domain.rooms.settings.Requirements;
import ca.ulaval.glo4002.inn.domain.travellers.diet.Diet;
import ca.ulaval.glo4002.inn.domain.travellers.diet.PortionWidthdrawal;

public class Metamorphe implements Species {

    private final Requirements requirements;
    private final Diet diet;

    public Metamorphe(Requirements requirements, Diet diet) {
        this.requirements = requirements;
        this.diet = diet;
    }

    public List<PortionWidthdrawal> eat(int requiredPortions) {
        return List.of(); // todo
    }

    public Species transform() {
        return null; // todo
    }
}
