package ca.ulaval.glo4002.inn.domain.travellers;

public record TravellerInfo(
        String existenceNumber,
        String travellerName,
        String species,
        int massKg,
        String homeDimension
) {
}
