package ca.ulaval.glo4002.inn.domain.travellers.stays.amenities;

import java.util.LinkedList;
import java.util.List;

import ca.ulaval.glo4002.inn.domain.Piece;
import ca.ulaval.glo4002.inn.domain.travellers.diet.Meal;

public class Amenities {

    private LinkedList<AmenitySubscribable> amenities;

    public Amenities(List<AmenitySubscribable> amenities) {
        this.amenities = new LinkedList<>(amenities);
    }

    public Meal applyAmenities(Meal initialMeal) {
        Meal meal = initialMeal;

        for (AmenitySubscribable amenity : amenities) {
            meal = amenity.applyToMeal(meal);
        }

        return meal;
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
