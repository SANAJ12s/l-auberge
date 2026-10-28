package ca.ulaval.glo4002.inn.interfaces.rest;

import ca.ulaval.glo4002.inn.domain.lastNightSummary.Departures;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.Servings;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.Shift;

public record LastNightSummary(
        int night,
        Servings servings,
        Departures departures,
        Shift shift) {
}
