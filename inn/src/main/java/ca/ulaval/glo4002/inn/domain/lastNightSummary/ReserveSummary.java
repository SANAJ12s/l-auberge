package ca.ulaval.glo4002.inn.domain.lastNightSummary;

import ca.ulaval.glo4002.inn.domain.pantry.FoodType;

import java.util.List;

public record ReserveSummary(
        FoodType foodType,
        int demand,
        List<String> cooks,
        int capacity,
        String freshnessKeeper,
        int stockAtServiceTime
) {
}
