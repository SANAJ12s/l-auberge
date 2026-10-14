package ca.ulaval.glo4002.inn.domain.lastNightSummary;

import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.travellers.ExistanceNumber;

public record Serving(ExistanceNumber existanceNumber, FoodType foodType, int required, int received) {
}
