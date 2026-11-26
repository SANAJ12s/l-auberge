package ca.ulaval.glo4002.inn.interfaces.rest.mappers;

import ca.ulaval.glo4002.inn.domain.pantry.Portion;
import ca.ulaval.glo4002.inn.domain.travellers.stays.StayBreakdown;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.AmenityType;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.travellers.BreakdownServingResponse;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.travellers.StayBreakdownResponse;

public class StayBreakdownMapper {

    public StayBreakdownResponse toResponse(StayBreakdown stayBreakdown) {
        return new StayBreakdownResponse(
                stayBreakdown.existenceNumber().value(),
                stayBreakdown.privateRoom(),
                stayBreakdown.baseAppetite(),
                stayBreakdown.baseRate().getAmount(),
                stayBreakdown.amenities().stream().map(AmenityType::toString).toList(),
                stayBreakdown.finalAppetite(),
                stayBreakdown.finalRate().getAmount(),
                stayBreakdown.servings().stream().map(this::toResponse).toList());
    }

    private BreakdownServingResponse toResponse(Portion portion) {
        return new BreakdownServingResponse(portion.foodType().toString(), portion.quantity());
    }
}
