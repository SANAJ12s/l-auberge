package ca.ulaval.glo4002.inn.interfaces.rest.mappers;

import java.util.List;

import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.actions.SubscribeAmenityAction;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.Amenity;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.AmenityFactory;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.rejections.RejectedAmenities;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.rejections.RejectedAmenity;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.request.AmenityRequest;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.amenities.AmenityRejectionResponse;
import jakarta.inject.Inject;

public class AmenityMapper {

    private final AmenityFactory amenityFactory;

    @Inject
    public AmenityMapper(AmenityFactory amenityFactory) {
        this.amenityFactory = amenityFactory;
    }

    public SubscribeAmenityAction toAction(String existenceNumber, AmenityRequest amenityRequest) {
        Amenity amenity = amenityFactory.createAmenity(amenityRequest.amenity(), amenityRequest.diet());
        return new SubscribeAmenityAction(new ExistenceNumber(existenceNumber), amenity);
    }

    public List<AmenityRejectionResponse> toResponse(RejectedAmenities rejectedAmenities) {
        return rejectedAmenities.getAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private AmenityRejectionResponse toResponse(RejectedAmenity rejectedAmenity) {
        return new AmenityRejectionResponse(
                rejectedAmenity.existenceNumber().value(),
                rejectedAmenity.amenity().toString(),
                rejectedAmenity.rejectedAtNight(),
                rejectedAmenity.reason().toString());
    }
}
