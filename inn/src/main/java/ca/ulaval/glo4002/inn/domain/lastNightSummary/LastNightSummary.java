package ca.ulaval.glo4002.inn.domain.lastNightSummary;

import java.util.List;

import ca.ulaval.glo4002.inn.domain.travellers.TransformationSummary;

public record LastNightSummary(
        int night,
        ServingsSummary servingsSummary,
        DeparturesSummary departuresSummary,
        ShiftSummary shiftSummary,
        List<KitchenSummary> reserves,
        TransformationSummary transformations) {
}
