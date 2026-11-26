package ca.ulaval.glo4002.inn.domain.lastNightSummary;

import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;

public record Serving(
        ExistenceNumber existenceNumber,
        FoodType foodType,
        int required,
        int received) {
}
