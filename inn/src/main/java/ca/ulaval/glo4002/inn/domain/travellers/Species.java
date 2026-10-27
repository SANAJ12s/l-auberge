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

    QUIDAM,
    PYROPHORE,
    PLANTAGENET,
    ONDIN,
    MENHIR,
    INVALID;

    public static Species fromString(String value) {
        for (Species species : Species.values()) {
            if (species.toString().equalsIgnoreCase(value)) {
                return species;
            }
        }
        return Species.INVALID;
    }

    public Ambiance getSuitableAmbiance() {
        return switch (this) {
            case QUIDAM -> new Ambiance(Atmosphere.STANDARD, Gravity.NORMAL, Temperature.TEMPERATE);
            case PYROPHORE -> new Ambiance(Atmosphere.STANDARD, Gravity.NORMAL, Temperature.HOT);
            case PLANTAGENET -> new Ambiance(Atmosphere.HUMID, Gravity.NORMAL, Temperature.HOT);
            case ONDIN -> new Ambiance(Atmosphere.HUMID, Gravity.LIGHT, Temperature.COLD);
            case MENHIR -> new Ambiance(Atmosphere.STANDARD, Gravity.HEAVY, Temperature.COLD);
            case INVALID -> new Ambiance(Atmosphere.INVALID, Gravity.INVALID, Temperature.INVALID);
        };
    }

    public static List<Species> suitedTo(Ambiance ambiance) {
        return Arrays.stream(values())
                .filter(species -> species != INVALID)
                .filter(species -> species.getSuitableAmbiance().equals(ambiance))
                .sorted(Comparator.comparing(Species::name))
                .toList();
    }

    public List<FoodType> getSuitableFoodTypes() {
        return switch (this) {
            case QUIDAM -> List.of(FoodType.MEAT, FoodType.PLANT);
            case PYROPHORE -> List.of(FoodType.MEAT);
            case PLANTAGENET, ONDIN -> List.of(FoodType.PLANT);
            case MENHIR -> List.of(FoodType.MINERAL);
            case INVALID -> List.of(FoodType.INVALID);
        };
    }

    public Map<FoodType, Integer> producedQuantity() {
        return switch (this) {
            case QUIDAM -> quantities(6, 6, 2);
            case PYROPHORE -> quantities(2, 10, 0);
            case PLANTAGENET -> quantities(10, 0, 2);
            case ONDIN -> quantities(8, 4, 0);
            case MENHIR -> quantities(0, 2, 12);
            case INVALID -> quantities(0, 0, 0);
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
        return producedQuantity().get(foodType) > 0;
    }
}
