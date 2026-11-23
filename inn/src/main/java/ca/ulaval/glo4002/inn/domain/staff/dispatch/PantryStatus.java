package ca.ulaval.glo4002.inn.domain.staff.dispatch;

import java.util.Set;

import ca.ulaval.glo4002.inn.domain.pantry.FoodType;

public record PantryStatus(boolean halfOrMoreExpires, Set<FoodType> expiringFoodTypes) {

    public PantryStatus {
        expiringFoodTypes = Set.copyOf(expiringFoodTypes);
    }

    public boolean hasExpiringReserve(FoodType foodType) {
        return expiringFoodTypes.contains(foodType);
    }
}
