package ca.ulaval.glo4002.inn.domain.lastNightSummary;

import java.util.List;

import ca.ulaval.glo4002.inn.domain.pantry.FoodType;

public record ReserveSummary(
        FoodType foodType,
        int demand,
        List<String> cooks,
        int capacity,
        String freshnessKeeper,
        int stockAtServiceTime) {
}
