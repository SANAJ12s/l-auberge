package ca.ulaval.glo4002.inn.domain.lastNightSummary;

import java.util.List;

public record LastNightSummary(
        int night,
        Servings servings,
        Departures departures,
        ShiftSummary shiftSummary,
        List<KitchenSummary> reserves) {
}
