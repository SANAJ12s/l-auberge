package ca.ulaval.glo4002.inn.domain.pantry;

public enum FoodType {

    PLANT,
    MEAT,
    MINERAL,
    INVALID;

    public static FoodType fromString(String value) {
        for (FoodType foodType : FoodType.values()) {
            if (foodType.toString().equalsIgnoreCase(value)) {
                return foodType;
            }
        }
        return FoodType.INVALID;
    }
}
