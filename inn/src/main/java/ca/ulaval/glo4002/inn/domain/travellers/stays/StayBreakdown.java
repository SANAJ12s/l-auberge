package ca.ulaval.glo4002.inn.domain.travellers.stays;

import java.util.List;

import ca.ulaval.glo4002.inn.domain.Piece;
import ca.ulaval.glo4002.inn.domain.pantry.Portion;
import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.AmenityType;

public record StayBreakdown(
        ExistenceNumber existenceNumber,
        boolean privateRoom,
        int baseAppetite,
        Piece baseRate,
        List<AmenityType> amenities,
        int finalAppetite,
        Piece finalRate,
        List<Portion> servings) {
}
