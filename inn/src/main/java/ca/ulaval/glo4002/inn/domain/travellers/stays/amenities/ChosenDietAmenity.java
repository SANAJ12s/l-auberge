package ca.ulaval.glo4002.inn.domain.travellers.stays.amenities;

import java.math.BigDecimal;

import ca.ulaval.glo4002.inn.domain.Piece;
import ca.ulaval.glo4002.inn.domain.travellers.diet.Diet;
import ca.ulaval.glo4002.inn.domain.travellers.diet.DietType;
import ca.ulaval.glo4002.inn.domain.travellers.diet.Meal;

public class ChosenDietAmenity extends Amenity {

    private Diet chosenDiet;

    public ChosenDietAmenity(Diet chosenDiet) {
        this.chosenDiet = chosenDiet;
    }

    @Override
    public AmenityType type() {
        return AmenityType.CHOSEN_DIET;
    }

    public DietType getChosenDietType() {
        return chosenDiet.type();
    }

    @Override
    protected Meal transform(Meal meal) {
        return meal.withDiet(chosenDiet);
    }

    @Override
    protected Piece price(Piece preAmenityRate) {
        Piece chosenDietFee = preAmenityRate.multiply(BigDecimal.valueOf(0.25));
        return preAmenityRate.add(chosenDietFee);
    }
}
