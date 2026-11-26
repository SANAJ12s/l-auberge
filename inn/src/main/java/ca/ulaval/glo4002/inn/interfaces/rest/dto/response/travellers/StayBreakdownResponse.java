package ca.ulaval.glo4002.inn.interfaces.rest.dto.response.travellers;

import java.math.BigDecimal;
import java.util.List;

public record StayBreakdownResponse(
        String existenceNumber,
        boolean privateRoom,
        int baseAppetite,
        BigDecimal baseRate,
        List<String> amenities,
        int finalAppetite,
        BigDecimal finalRate,
        List<BreakdownServingResponse> servings) {
}
