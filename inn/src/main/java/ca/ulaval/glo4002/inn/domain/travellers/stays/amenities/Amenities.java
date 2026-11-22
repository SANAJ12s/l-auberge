package ca.ulaval.glo4002.inn.domain.travellers.stays.amenities;

import java.util.LinkedList;
import java.util.List;

import ca.ulaval.glo4002.inn.domain.Piece;
import ca.ulaval.glo4002.inn.domain.travellers.stays.StayFoodInfo;

public class Amenities {

    private LinkedList<AmenitySubscribable> amenities;

    public Amenities(List<AmenitySubscribable> amenities) {
        this.amenities = new LinkedList<>(amenities);
    }

    public StayFoodInfo applyAmenities(StayFoodInfo initialStayFoodInfo) {
        StayFoodInfo newStayFoodInfo = initialStayFoodInfo;

        for (AmenitySubscribable amenity : amenities) {
            newStayFoodInfo = amenity.applyAmenityFoodInfo(newStayFoodInfo);
        }

        return newStayFoodInfo;
    }

    public Piece applyPricing(Piece initialPrice) {
        Piece newPrice = initialPrice;

        for (AmenitySubscribable amenity : amenities) {
            newPrice = amenity.calculateAmenityPricing(newPrice);
        }

        return newPrice;
    }

    public void addAmenity(AmenitySubscribable amenity) {
        amenities.addLast(amenity);
    }

    public List<AmenitySubscribable> getAmenities() {
        return List.copyOf(amenities);
    }
}
