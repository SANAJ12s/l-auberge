package ca.ulaval.glo4002.inn.domain.travellers.stays.amenities;

import java.math.BigDecimal;

import ca.ulaval.glo4002.inn.domain.Piece;
import ca.ulaval.glo4002.inn.domain.travellers.diet.Meal;

public class SetMenuAmenity extends Amenity {

    @Override
    public AmenityType type() {
        return AmenityType.SET_MENU;
    }

    @Override
    protected Meal transform(Meal meal) {
        return meal.withOneMorePortion();
    }

    @Override
    protected Piece price(Piece preAmenityRate) {
        Piece setMenuFee = new Piece(BigDecimal.valueOf(40));
        return preAmenityRate.add(setMenuFee);
    }
}
