package ca.ulaval.glo4002.inn.domain.travellers.stays.amenities;

import ca.ulaval.glo4002.inn.domain.Piece;
import ca.ulaval.glo4002.inn.domain.travellers.stays.StayFoodInfo;

public interface AmenitySubscribable {

    StayFoodInfo applyAmenityFoodInfo(StayFoodInfo stayFoodInfo);

    Piece calculateAmenityPricing(Piece preAmenityRate);
}
