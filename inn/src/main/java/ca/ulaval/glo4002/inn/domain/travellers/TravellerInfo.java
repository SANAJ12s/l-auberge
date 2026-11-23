package ca.ulaval.glo4002.inn.domain.travellers;

import ca.ulaval.glo4002.inn.domain.species.Species;

public record TravellerInfo(
        ExistenceNumber existenceNumber,
        String travellerName,
        Species species,
        int massKg,
        HomeDimension homeDimension) {
}
