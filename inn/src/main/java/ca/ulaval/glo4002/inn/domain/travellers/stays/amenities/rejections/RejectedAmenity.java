package ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.rejections;

import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;

public record RejectedAmenity(
        ExistenceNumber existenceNumber,
        String amenity,
        int rejectedAtNight,
        AmenityRefusal reason) {
}
