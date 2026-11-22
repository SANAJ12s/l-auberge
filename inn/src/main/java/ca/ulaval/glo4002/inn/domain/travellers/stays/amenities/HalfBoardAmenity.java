package ca.ulaval.glo4002.inn.domain.travellers.stays.amenities;

import java.math.BigDecimal;

import ca.ulaval.glo4002.inn.domain.Piece;
import ca.ulaval.glo4002.inn.domain.travellers.stays.StayFoodInfo;

public class HalfBoardAmenity implements AmenitySubscribable {

    @Override
    public StayFoodInfo applyAmenityFoodInfo(StayFoodInfo stayFoodInfo) {
        int newAppetite = (int) Math.ceil((double) stayFoodInfo.appetite() / 2);
        return new StayFoodInfo(newAppetite, stayFoodInfo.chosenDiet());
    }

    @Override
    public Piece calculateAmenityPricing(Piece preAmenityRate) {
        Piece halfBoardBenefit = preAmenityRate.multiply(BigDecimal.valueOf(0.20));
        return preAmenityRate.subtract(halfBoardBenefit);
    }
}
