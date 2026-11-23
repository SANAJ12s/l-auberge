package ca.ulaval.glo4002.inn.domain.travellers.stays.amenities;

import java.math.BigDecimal;

import ca.ulaval.glo4002.inn.domain.Piece;
import ca.ulaval.glo4002.inn.domain.travellers.diet.Meal;

public class HalfBoardAmenity implements AmenitySubscribable {

    @Override
    public Meal applyToMeal(Meal meal) {
        return meal.halved();
    }

    @Override
    public Piece calculateAmenityPricing(Piece preAmenityRate) {
        Piece halfBoardBenefit = preAmenityRate.multiply(BigDecimal.valueOf(0.20));
        return preAmenityRate.subtract(halfBoardBenefit);
    }
}
