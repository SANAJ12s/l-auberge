package ca.ulaval.glo4002.consulate.interfaces.rest.dto.response.hearing;

import java.math.BigDecimal;
import java.util.List;

public record CrossingResponse(
        String dimension,
        int entryQuota,
        int quotaUsed,
        int quotaLost,
        List<String> boardedTravellers,
        BigDecimal crossingFee,
        BigDecimal feePerTraveller,
        BigDecimal collected) {

    public CrossingResponse {
        boardedTravellers = List.copyOf(boardedTravellers);
    }
}
