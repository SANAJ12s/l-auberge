package ca.ulaval.glo4002.inn.domain.travellers.stays.amenities;

import java.math.BigDecimal;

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
    protected BigDecimal price(BigDecimal preAmenityRate) {
        BigDecimal setMenuFee = BigDecimal.valueOf(40);
        return preAmenityRate.add(setMenuFee);
    }
}
