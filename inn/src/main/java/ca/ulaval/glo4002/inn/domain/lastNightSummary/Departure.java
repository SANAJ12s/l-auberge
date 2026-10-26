package ca.ulaval.glo4002.inn.domain.lastNightSummary;

import ca.ulaval.glo4002.inn.domain.travellers.ExistanceNumber;

public record Departure(ExistanceNumber existanceNumber, Cause cause) {
}
