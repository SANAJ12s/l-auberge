package ca.ulaval.glo4002.inn.interfaces.rest.mappers;

import java.util.List;

import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.rejections.RejectedAmenities;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.rejections.RejectedAmenity;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.amenities.AmenityRejectionResponse;

public class AmenityMapper {

    public List<AmenityRejectionResponse> toResponse(RejectedAmenities rejectedAmenities) {
        return rejectedAmenities.getAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private AmenityRejectionResponse toResponse(RejectedAmenity rejectedAmenity) {
        return new AmenityRejectionResponse(
                rejectedAmenity.existenceNumber().value(),
                rejectedAmenity.amenity(),
                rejectedAmenity.rejectedAtNight(),
                rejectedAmenity.reason().toString());
    }
}
