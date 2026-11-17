package ca.ulaval.glo4002.inn.domain.travellers.stays.amenities;

import java.math.BigDecimal;
import java.util.List;

import ca.ulaval.glo4002.inn.domain.Piece;
import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.travellers.stays.StayFoodInfo;

public class ChosenDietAmenity implements AmenitySubscribable {

    private FoodType chosenDiet;

    public ChosenDietAmenity(FoodType chosenDiet) {
        this.chosenDiet = chosenDiet;
    }

    @Override
    public StayFoodInfo applyAmenityFoodInfo(StayFoodInfo stayFoodInfo) {
        return new StayFoodInfo(stayFoodInfo.appetite(), List.of(chosenDiet));
    }

    @Override
    public Piece calculateAmenityPricing(Piece preAmenityRate) {
        Piece chosenDietFee = preAmenityRate.multiply(BigDecimal.valueOf(0.25));
        return preAmenityRate.add(chosenDietFee);
    }
}
