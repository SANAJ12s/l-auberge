package ca.ulaval.glo4002.inn.domain.travellers.stays.amenities;

import java.math.BigDecimal;

import ca.ulaval.glo4002.inn.domain.Piece;
import ca.ulaval.glo4002.inn.domain.travellers.diet.Diet;
import ca.ulaval.glo4002.inn.domain.travellers.diet.Meal;

public class ChosenDietAmenity implements AmenitySubscribable {

    private Diet chosenDiet;

    public ChosenDietAmenity(Diet chosenDiet) {
        this.chosenDiet = chosenDiet;
    }

    @Override
    public Meal applyToMeal(Meal meal) {
        return meal.withDiet(chosenDiet);
    }

    @Override
    public Piece calculateAmenityPricing(Piece preAmenityRate) {
        Piece chosenDietFee = preAmenityRate.multiply(BigDecimal.valueOf(0.25));
        return preAmenityRate.add(chosenDietFee);
    }
}
