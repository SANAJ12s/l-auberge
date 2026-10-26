package ca.ulaval.glo4002.inn.domain.travellers;

public record TravellerInfo(
        ExistenceNumber existenceNumber,
        String travellerName,
        Species species,
        int massKg,
        HomeDimension homeDimension) {
}
