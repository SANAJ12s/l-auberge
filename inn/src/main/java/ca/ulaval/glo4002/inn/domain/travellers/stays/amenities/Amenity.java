package ca.ulaval.glo4002.inn.domain.travellers.stays.amenities;

import java.math.BigDecimal;

import ca.ulaval.glo4002.inn.domain.travellers.diet.Meal;

public abstract class Amenity {

    private int effectiveFromNight;

    public abstract AmenityType type();

    public void takeEffectFrom(int night) {
        effectiveFromNight = night;
    }

    public int getEffectiveFromNight() {
        return effectiveFromNight;
    }

    public Meal applyToMeal(int night, Meal meal) {
        if (!isEffectiveAt(night)) {
            return meal;
        }
        return transform(meal);
    }

    public BigDecimal calculateAmenityPricing(int night, BigDecimal preAmenityRate) {
        if (!isEffectiveAt(night)) {
            return preAmenityRate;
        }
        return price(preAmenityRate);
    }

    protected abstract Meal transform(Meal meal);

    protected abstract BigDecimal price(BigDecimal preAmenityRate);

    private boolean isEffectiveAt(int night) {
        return night >= effectiveFromNight;
    }
}
