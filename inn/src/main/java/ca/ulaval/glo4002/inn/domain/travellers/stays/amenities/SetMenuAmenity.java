package ca.ulaval.glo4002.inn.domain.travellers.stays.amenities;

import java.math.BigDecimal;

import ca.ulaval.glo4002.inn.domain.Piece;
import ca.ulaval.glo4002.inn.domain.travellers.diet.Meal;

public class SetMenuAmenity extends Amenity {

    private static final NightlyRate SET_MENU_FEE = new NightlyRate(new Piece(BigDecimal.valueOf(40)));

    @Override
    public AmenityType type() {
        return AmenityType.SET_MENU;
    }

    @Override
    protected Meal transform(Meal meal) {
        return meal.withOneMorePortion();
    }

    @Override
    protected NightlyRate price(NightlyRate preAmenityRate) {
        return preAmenityRate.add(SET_MENU_FEE);
    }
}
