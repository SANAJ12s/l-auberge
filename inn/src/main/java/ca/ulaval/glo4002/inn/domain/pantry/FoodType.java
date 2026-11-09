package ca.ulaval.glo4002.inn.domain.pantry;

import java.util.List;

public enum FoodType {

    PLANT(3),
    MEAT(4),
    MINERAL(20),
    INVALID(0);

    private final int shelfLifeInNights;

    FoodType(int shelfLifeInNights) {
        this.shelfLifeInNights = shelfLifeInNights;
    }

    public int getShelfLifeInNights() {
        return shelfLifeInNights;
    }

    public static FoodType fromString(String value) {
        for (FoodType foodType : FoodType.values()) {
            if (foodType.toString().equalsIgnoreCase(value)) {
                return foodType;
            }
        }
        return FoodType.INVALID;
    }

    public static List<FoodType> inKitchenOrder() {
        return List.of(MEAT, PLANT, MINERAL);
    }
}
