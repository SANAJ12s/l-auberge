package ca.ulaval.glo4002.inn.domain.species;

import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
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

    public Species createSpecies(String name) {
        SpeciesType type = SpeciesType.fromString(name);
        if (type == null) {
            return null;
        }
        return createSpecies(type);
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

    public NonMetamorphableSpecies createStaffSpecies(String name) {
        SpeciesType type = SpeciesType.fromString(name);
        return staffSpecies().stream()
                .filter(species -> species.type() == type)
                .findFirst()
                .orElse(null);
    }

    public List<SpeciesType> staffSpeciesSuitedTo(Requirements requirements) {
        return staffSpecies().stream()
                .filter(species -> species.isSuitedTo(requirements))
                .map(Species::type)
                .sorted(Comparator.comparing(SpeciesType::name))
                .toList();
    }

    private List<NonMetamorphableSpecies> staffSpecies() {
        return List.of(createQuidam(), createPyrophore(), createPlantagenet(), createMerfolk(), createMenhir());
    }

    private Quidam createQuidam() {
        Requirements requirements = new Requirements(Atmosphere.STANDARD, Gravity.NORMAL, Temperature.TEMPERATE);
        Diet diet = dietFactory.createDiet(DietType.OMNIVORE);
        return new Quidam(requirements, diet, yields(6, 6, 2));
    }

    private Pyrophore createPyrophore() {
        Requirements requirements = new Requirements(Atmosphere.STANDARD, Gravity.NORMAL, Temperature.HOT);
        Diet diet = dietFactory.createDiet(DietType.CARNIVORE);
        return new Pyrophore(requirements, diet, yields(2, 10, 0));
    }

    private Plantagenet createPlantagenet() {
        Requirements requirements = new Requirements(Atmosphere.HUMID, Gravity.NORMAL, Temperature.HOT);
        Diet diet = dietFactory.createDiet(DietType.HERBIVORE);
        return new Plantagenet(requirements, diet, yields(10, 0, 2));
    }

    private Merfolk createMerfolk() {
        Requirements requirements = new Requirements(Atmosphere.HUMID, Gravity.LIGHT, Temperature.COLD);
        Diet diet = dietFactory.createDiet(DietType.HERBIVORE);
        return new Merfolk(requirements, diet, yields(8, 4, 0));
    }

    private Menhir createMenhir() {
        Requirements requirements = new Requirements(Atmosphere.STANDARD, Gravity.HEAVY, Temperature.COLD);
        Diet diet = dietFactory.createDiet(DietType.LITHOVORE);
        return new Menhir(requirements, diet, yields(0, 2, 12));
    }

    private Metamorphe createMetamorphe() {
        Requirements requirements = new Requirements(Atmosphere.STANDARD, Gravity.NORMAL, Temperature.TEMPERATE);
        Diet diet = dietFactory.createDiet(DietType.OMNIVORE);
        return new Metamorphe(requirements, diet);
    }

    private Map<FoodType, Integer> yields(int plant, int meat, int mineral) {
        Map<FoodType, Integer> yields = new EnumMap<>(FoodType.class);
        yields.put(FoodType.PLANT, plant);
        yields.put(FoodType.MEAT, meat);
        yields.put(FoodType.MINERAL, mineral);
        return Collections.unmodifiableMap(yields);
    }
}
