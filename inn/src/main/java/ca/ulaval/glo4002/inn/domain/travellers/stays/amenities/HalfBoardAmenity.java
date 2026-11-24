package ca.ulaval.glo4002.inn.domain.travellers.stays.amenities;

import java.math.BigDecimal;

import ca.ulaval.glo4002.inn.domain.Piece;
import ca.ulaval.glo4002.inn.domain.travellers.diet.Meal;

public class HalfBoardAmenity extends Amenity {

    @Override
    public AmenityType type() {
        return AmenityType.HALF_BOARD;
    }

    @Override
    protected Meal transform(Meal meal) {
        return meal.halved();
    }

    @Override
    protected Piece price(Piece preAmenityRate) {
        Piece halfBoardBenefit = preAmenityRate.multiply(BigDecimal.valueOf(0.20));
        return preAmenityRate.subtract(halfBoardBenefit);
    }
}
