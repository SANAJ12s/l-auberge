package ca.ulaval.glo4002.inn.interfaces.rest.dto.response.amenities;

public record AmenityRejectionResponse(
        String existenceNumber,
        String amenity,
        int rejectedAtNight,
        String reason) {
}
