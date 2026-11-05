package ca.ulaval.glo4002.inn.domain.lastNightSummary;

public record LastNightSummary(
        int night,
        Servings servings,
        Departures departures,
        ShiftSummary shiftSummary) {
}
