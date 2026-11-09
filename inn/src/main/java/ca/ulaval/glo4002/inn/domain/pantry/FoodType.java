package ca.ulaval.glo4002.inn.domain.pantry;

import java.util.List;

public enum FoodType {

    PLANT(3, 40),
    MEAT(4, 30),
    MINERAL(20, 100),
    INVALID(0, 0);

    private final int shelfLifeInNights;
    private final int maxStockingCapacity;

    FoodType(int shelfLifeInNights, int maxStockingCapacity) {
        this.shelfLifeInNights = shelfLifeInNights;
        this.maxStockingCapacity = maxStockingCapacity;
    }

    public int getShelfLifeInNights() {
        return shelfLifeInNights;
    }

    public int getMaxStockingCapacity() {
        return maxStockingCapacity;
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
