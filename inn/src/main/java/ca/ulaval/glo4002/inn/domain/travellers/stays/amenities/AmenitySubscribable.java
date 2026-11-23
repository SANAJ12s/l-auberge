package ca.ulaval.glo4002.inn.domain.travellers.stays.amenities;

import ca.ulaval.glo4002.inn.domain.Piece;
import ca.ulaval.glo4002.inn.domain.travellers.diet.Meal;

public interface AmenitySubscribable {

    Meal applyToMeal(Meal meal);

    Piece calculateAmenityPricing(Piece preAmenityRate);
}
