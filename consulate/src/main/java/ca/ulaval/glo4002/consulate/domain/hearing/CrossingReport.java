package ca.ulaval.glo4002.consulate.domain.hearing;

import java.math.BigDecimal;
import java.util.List;

import ca.ulaval.glo4002.consulate.domain.dimensions.HomeDimension;

public record CrossingReport(
        HomeDimension dimension,
        int entryQuota,
        int quotaUsed,
        int quotaLost,
        List<String> boardedTravellers,
        BigDecimal crossingFee,
        BigDecimal feePerTraveller,
        BigDecimal collected) {

    public CrossingReport {
        boardedTravellers = List.copyOf(boardedTravellers);
    }
}
