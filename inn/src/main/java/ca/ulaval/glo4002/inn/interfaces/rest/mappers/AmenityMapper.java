package ca.ulaval.glo4002.inn.interfaces.rest.mappers;

import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.actions.SubscribeAmenityAction;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.Amenity;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.AmenityFactory;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.request.AmenityRequest;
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
}
