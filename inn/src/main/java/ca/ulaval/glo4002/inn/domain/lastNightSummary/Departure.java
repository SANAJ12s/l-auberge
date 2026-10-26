package ca.ulaval.glo4002.inn.domain.lastNightSummary;

import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;

public record Departure(ExistenceNumber existenceNumber, Cause cause) {
}
