package ca.ulaval.glo4002.inn.domain.species;

import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import ca.ulaval.glo4002.inn.domain.rooms.settings.Atmosphere;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Gravity;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Requirements;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Temperature;
import ca.ulaval.glo4002.inn.domain.travellers.diet.DietFactory;
import ca.ulaval.glo4002.inn.domain.travellers.diet.DietType;

public class SpeciesFactory {

    private final DietFactory dietFactory;
    private final Map<SpeciesType, CookingYields> staffCookingYields = new EnumMap<>(SpeciesType.class);

    public SpeciesFactory(DietFactory dietFactory) {
        this.dietFactory = dietFactory;
        staffCookingYields.put(SpeciesType.QUIDAM, new CookingYields(6, 6, 2));
        staffCookingYields.put(SpeciesType.PYROPHORE, new CookingYields(2, 10, 0));
        staffCookingYields.put(SpeciesType.PLANTAGENET, new CookingYields(10, 0, 2));
        staffCookingYields.put(SpeciesType.MERFOLK, new CookingYields(8, 4, 0));
        staffCookingYields.put(SpeciesType.MENHIR, new CookingYields(0, 2, 12));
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
            case QUIDAM -> ordinary(type, DietType.OMNIVORE);
            case PYROPHORE -> ordinary(type, DietType.CARNIVORE);
            case PLANTAGENET -> ordinary(type, DietType.HERBIVORE);
            case MERFOLK -> ordinary(type, DietType.HERBIVORE);
            case MENHIR -> ordinary(type, DietType.LITHOVORE);
            case METAMORPH -> new Species(naturalForm(type, DietType.OMNIVORE), new Shapeshifting());
        };
    }

    public StaffSpecies createStaffSpecies(String name) {
        SpeciesType type = SpeciesType.fromString(name);
        if (type == null || !staffCookingYields.containsKey(type)) {
            return null;
        }
        return createStaffSpecies(type);
    }

    public List<SpeciesType> staffSpeciesSuitedTo(Requirements requirements) {
        return staffCookingYields.keySet()
                .stream()
                .map(this::createStaffSpecies)
                .filter(species -> species.isSuitedTo(requirements))
                .map(StaffSpecies::type)
                .sorted(Comparator.comparing(SpeciesType::name))
                .toList();
    }

    private StaffSpecies createStaffSpecies(SpeciesType type) {
        return new StaffSpecies(type, requirementsOf(type), staffCookingYields.get(type));
    }

    private Species ordinary(SpeciesType type, DietType dietType) {
        return new Species(naturalForm(type, dietType), new NoMetamorphosis());
    }

    private Form naturalForm(SpeciesType type, DietType dietType) {
        return new Form(type, requirementsOf(type), dietFactory.createDiet(dietType));
    }

    private Requirements requirementsOf(SpeciesType type) {
        return switch (type) {
            case QUIDAM, METAMORPH -> new Requirements(Atmosphere.STANDARD, Gravity.NORMAL, Temperature.TEMPERATE);
            case PYROPHORE -> new Requirements(Atmosphere.STANDARD, Gravity.NORMAL, Temperature.HOT);
            case PLANTAGENET -> new Requirements(Atmosphere.HUMID, Gravity.NORMAL, Temperature.HOT);
            case MERFOLK -> new Requirements(Atmosphere.HUMID, Gravity.LIGHT, Temperature.COLD);
            case MENHIR -> new Requirements(Atmosphere.STANDARD, Gravity.HEAVY, Temperature.COLD);
        };
    }
}
