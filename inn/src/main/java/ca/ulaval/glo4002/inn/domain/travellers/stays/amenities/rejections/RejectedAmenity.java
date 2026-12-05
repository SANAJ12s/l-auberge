package ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.rejections;

import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.AmenityType;

public record RejectedAmenity(
        ExistenceNumber existenceNumber,
        AmenityType amenity,
        int rejectedAtNight,
        AmenityRefusal reason) {
}
