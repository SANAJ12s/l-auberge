package ca.ulaval.glo4002.inn.domain.travellers;

import java.util.Arrays;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Ambiance;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Atmosphere;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Gravity;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Temperature;

public enum Species {

    QUIDAM(
            new Ambiance(Atmosphere.STANDARD, Gravity.NORMAL, Temperature.TEMPERATE),
            List.of(FoodType.MEAT, FoodType.PLANT)),
    PYROPHORE(
            new Ambiance(Atmosphere.STANDARD, Gravity.NORMAL, Temperature.HOT),
            List.of(FoodType.MEAT)),
    PLANTAGENET(
            new Ambiance(Atmosphere.HUMID, Gravity.NORMAL, Temperature.HOT),
            List.of(FoodType.PLANT)),
    MERFOLK(
            new Ambiance(Atmosphere.HUMID, Gravity.LIGHT, Temperature.COLD),
            List.of(FoodType.PLANT)),
    MENHIR(
            new Ambiance(Atmosphere.STANDARD, Gravity.HEAVY, Temperature.COLD),
            List.of(FoodType.MINERAL));

    private final Ambiance suitableAmbiance;
    private final List<FoodType> suitableFoodTypes;

    Species(Ambiance suitableAmbiance, List<FoodType> suitableFoodTypes) {
        this.suitableAmbiance = suitableAmbiance;
        this.suitableFoodTypes = suitableFoodTypes;
    }

    public static Species fromString(String value) {
        for (Species species : Species.values()) {
            if (species.toString().equalsIgnoreCase(value)) {
                return species;
            }
        }
        return null;
    }

    public Ambiance getSuitableAmbiance() {
        return suitableAmbiance;
    }

    public static List<Species> suitedTo(Ambiance ambiance) {
        return Arrays.stream(values())
                .filter(species -> species.getSuitableAmbiance().equals(ambiance))
                .sorted(Comparator.comparing(Species::name))
                .toList();
    }

    public List<FoodType> getSuitableFoodTypes() {
        return suitableFoodTypes;
    }

    public Map<FoodType, Integer> cookingYields() {
        // TODO: changer pour propriété d'enum ?
        return switch (this) {
            case QUIDAM -> quantities(6, 6, 2);
            case PYROPHORE -> quantities(2, 10, 0);
            case PLANTAGENET -> quantities(10, 0, 2);
            case MERFOLK -> quantities(8, 4, 0);
            case MENHIR -> quantities(0, 2, 12);
        };
    }

    private static Map<FoodType, Integer> quantities(int plant, int meat, int mineral) {
        Map<FoodType, Integer> quantities = new EnumMap<>(FoodType.class);
        quantities.put(FoodType.PLANT, plant);
        quantities.put(FoodType.MEAT, meat);
        quantities.put(FoodType.MINERAL, mineral);
        return quantities;
    }

    public boolean produces(FoodType foodType) {
        return cookingYields().get(foodType) > 0;
    }
}
