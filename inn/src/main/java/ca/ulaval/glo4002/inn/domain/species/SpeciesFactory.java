package ca.ulaval.glo4002.inn.domain.species;

import ca.ulaval.glo4002.inn.domain.rooms.settings.Atmosphere;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Gravity;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Requirements;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Temperature;
import ca.ulaval.glo4002.inn.domain.travellers.diet.Diet;
import ca.ulaval.glo4002.inn.domain.travellers.diet.DietFactory;
import ca.ulaval.glo4002.inn.domain.travellers.diet.DietType;

public class SpeciesFactory {

    private final DietFactory dietFactory;

    public SpeciesFactory(DietFactory dietFactory) {
        this.dietFactory = dietFactory;
    }

    public Species createSpecies(SpeciesType type) {
        return switch (type) {
            case QUIDAM -> createQuidam();
            case PYROPHORE -> createPyrophore();
            case PLANTAGENET -> createPlantagenet();
            case MERFOLK -> createMerfolk();
            case MENHIR -> createMenhir();
            case METAMORPHE -> createMetamorphe();
        };
    }

    private Quidam createQuidam() {
        Requirements requirements = new Requirements(Atmosphere.STANDARD, Gravity.NORMAL, Temperature.TEMPERATE);
        Diet diet = dietFactory.createDiet(DietType.OMNIVORE);
        return new Quidam(requirements, diet);
    }

    private Pyrophore createPyrophore() {
        Requirements requirements = new Requirements(Atmosphere.STANDARD, Gravity.NORMAL, Temperature.HOT);
        Diet diet = dietFactory.createDiet(DietType.CARNIVORE);
        return new Pyrophore(requirements, diet);
    }

    private Plantagenet createPlantagenet() {
        Requirements requirements = new Requirements(Atmosphere.HUMID, Gravity.NORMAL, Temperature.HOT);
        Diet diet = dietFactory.createDiet(DietType.HERBIVORE);
        return new Plantagenet(requirements, diet);
    }

    private Merfolk createMerfolk() {
        Requirements requirements = new Requirements(Atmosphere.HUMID, Gravity.LIGHT, Temperature.COLD);
        Diet diet = dietFactory.createDiet(DietType.HERBIVORE);
        return new Merfolk(requirements, diet);
    }

    private Menhir createMenhir() {
        Requirements requirements = new Requirements(Atmosphere.STANDARD, Gravity.HEAVY, Temperature.COLD);
        Diet diet = dietFactory.createDiet(DietType.LITHOVORE);
        return new Menhir(requirements, diet);
    }

    private Metamorphe createMetamorphe() {
        Requirements requirements = new Requirements(Atmosphere.STANDARD, Gravity.NORMAL, Temperature.TEMPERATE);
        Diet diet = dietFactory.createDiet(DietType.OMNIVORE);
        return new Metamorphe(requirements, diet);
    }
}
