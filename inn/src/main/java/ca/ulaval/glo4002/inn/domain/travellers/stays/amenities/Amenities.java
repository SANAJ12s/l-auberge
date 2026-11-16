package ca.ulaval.glo4002.inn.domain.travellers.stays.amenities;

import java.util.List;

import ca.ulaval.glo4002.inn.domain.Piece;
import ca.ulaval.glo4002.inn.domain.travellers.stays.StayFoodInfo;

public class Amenities {

    private List<AmenitySubscribable> amenities;

    public Amenities(List<AmenitySubscribable> amenities) {
        this.amenities = amenities;
    }

    public AmenitySummary applyAmenities(Piece initialPrice, StayFoodInfo initialStayFoodInfo) {
        StayFoodInfo newStayFoodInfo = initialStayFoodInfo;
        Piece newPrice = initialPrice;

        for (AmenitySubscribable amenity : amenities) {
            newStayFoodInfo = amenity.applyAmenityFoodInfo(newStayFoodInfo);
            newPrice = amenity.calculateAmenityPricing(newPrice);
        }

        return new AmenitySummary(newPrice, newStayFoodInfo);
    }

    public void addAmenity(AmenitySubscribable amenity) {
        amenities.addLast(amenity);
    }

    public List<AmenitySubscribable> getAmenities() {
        return List.copyOf(amenities);
    }
}
