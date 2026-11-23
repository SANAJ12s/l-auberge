package ca.ulaval.glo4002.inn.domain.travellers.stays.amenities;

import java.math.BigDecimal;

import ca.ulaval.glo4002.inn.domain.Piece;
import ca.ulaval.glo4002.inn.domain.travellers.diet.Meal;

public class SetMenuAmenity implements AmenitySubscribable {

    @Override
    public Meal applyToMeal(Meal meal) {
        return meal.withOneMorePortion();
    }

    @Override
    public Piece calculateAmenityPricing(Piece preAmenityRate) {
        Piece setMenuFee = new Piece(BigDecimal.valueOf(40));
        return preAmenityRate.add(setMenuFee);
    }
}
