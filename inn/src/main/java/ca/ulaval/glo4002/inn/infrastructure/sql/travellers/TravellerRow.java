package ca.ulaval.glo4002.inn.infrastructure.sql.travellers;

public record TravellerRow(String existanceNumber, String travellerName, String species, int massKg,
        String homeDimension) {
}
