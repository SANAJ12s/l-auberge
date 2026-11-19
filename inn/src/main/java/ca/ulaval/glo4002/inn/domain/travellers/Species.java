package ca.ulaval.glo4002.inn.domain.travellers;

import java.util.Arrays;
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

public enum Species {

    // devenir vrai class -> avoir enfant
    // from string -> ui !!
    QUIDAM(new Requirements(Atmosphere.STANDARD, Gravity.NORMAL, Temperature.TEMPERATE), Diet.OMNIVORE,
            yields(6, 6, 2)),
    PYROPHORE(new Requirements(Atmosphere.STANDARD, Gravity.NORMAL, Temperature.HOT), Diet.CARNIVORE, yields(2, 10, 0)),
    PLANTAGENET(new Requirements(Atmosphere.HUMID, Gravity.NORMAL, Temperature.HOT), Diet.HERBIVORE, yields(10, 0, 2)),
    MERFOLK(new Requirements(Atmosphere.HUMID, Gravity.LIGHT, Temperature.COLD), Diet.HERBIVORE, yields(8, 4, 0)),
    MENHIR(new Requirements(Atmosphere.STANDARD, Gravity.HEAVY, Temperature.COLD), Diet.LITHOVORE, yields(0, 2, 12));

    private final Requirements suitableRequirements;
    private final Diet diet;
    private final Map<FoodType, Integer> cookingYields;

    Species(Requirements suitableRequirements, Diet diet, Map<FoodType, Integer> cookingYields) {
        this.suitableRequirements = suitableRequirements;
        this.diet = diet;
        this.cookingYields = cookingYields;
    }

    private static Map<FoodType, Integer> yields(int plant, int meat, int mineral) {
        Map<FoodType, Integer> yields = new EnumMap<>(FoodType.class);
        yields.put(FoodType.PLANT, plant);
        yields.put(FoodType.MEAT, meat);
        yields.put(FoodType.MINERAL, mineral);
        return Collections.unmodifiableMap(yields);
    }

    public static Species fromString(String value) {
        for (Species species : Species.values()) {
            if (species.toString().equalsIgnoreCase(value)) {
                return species;
            }
        }
        return null;
    }

    public Requirements getSuitableAmbiance() {
        return suitableRequirements;
    }
    // pas bon static !

    public List<Species> suitedTo(Requirements requirements) {
        return Arrays.stream(values())
                .filter(species -> species.getSuitableAmbiance().equals(requirements))
                .sorted(Comparator.comparing(Species::name))
                .toList();
    }

    public List<FoodType> getSuitableFoodTypes() {
        return diet.getFoodTypes();
    }

    public Map<FoodType, Integer> cookingYields() {
        return cookingYields;
    }

    public boolean produces(FoodType foodType) {
        return cookingYields.get(foodType) > 0;
    }

}
