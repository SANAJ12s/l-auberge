package ca.ulaval.glo4002.inn.domain.travellers.stays.amenities;

import java.math.BigDecimal;
import java.util.LinkedList;
import java.util.List;

import ca.ulaval.glo4002.inn.domain.Piece;
import ca.ulaval.glo4002.inn.domain.travellers.diet.Meal;

public class Amenities {

    private LinkedList<Amenity> amenities;

    public Amenities(List<Amenity> amenities) {
        this.amenities = new LinkedList<>(amenities);
    }

    public Meal applyAmenities(int night, Meal initialMeal) {
        Meal meal = initialMeal;

        for (Amenity amenity : amenities) {
            meal = amenity.applyToMeal(night, meal);
        }

        return meal;
    }

    public Piece applyPricing(int night, Piece initialPrice) {
        BigDecimal newPrice = initialPrice.getAmount();

        for (Amenity amenity : amenities) {
            newPrice = amenity.calculateAmenityPricing(night, newPrice);
        }

        return new Piece(newPrice);
    }

    public void subscribe(Amenity amenity) {
        amenities.addLast(amenity);
    }

    public List<Amenity> getAmenities() {
        return List.copyOf(amenities);
    }

    public List<AmenityType> types() {
        return amenities.stream().map(Amenity::type).toList();
    }
}
