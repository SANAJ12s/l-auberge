package ca.ulaval.glo4002.inn.domain.travellers.stays.amenities;

import ca.ulaval.glo4002.inn.domain.Piece;
import ca.ulaval.glo4002.inn.domain.travellers.stays.StayFoodInfo;

public record AmenitySummary(Piece finalPrice, StayFoodInfo stayFoodInfo) {
}
