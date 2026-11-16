package ca.ulaval.glo4002.inn.domain.travellers.stays.amenities;

import java.math.BigDecimal;

import ca.ulaval.glo4002.inn.domain.Piece;
import ca.ulaval.glo4002.inn.domain.travellers.stays.StayFoodInfo;

public class SetMenuAmenity implements AmenitySubscribable {

    @Override
    public StayFoodInfo applyAmenityFoodInfo(StayFoodInfo stayFoodInfo) {
        int newAppetite = stayFoodInfo.appetite() + 1;
        return new StayFoodInfo(newAppetite, stayFoodInfo.chosenDiet());
    }

    @Override
    public Piece calculateAmenityPricing(Piece preAmenityRate) {
        Piece setMenuFee = new Piece(BigDecimal.valueOf(40));
        return preAmenityRate.add(setMenuFee);
    }
}
