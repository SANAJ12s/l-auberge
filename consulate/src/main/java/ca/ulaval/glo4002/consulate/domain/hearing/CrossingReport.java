package ca.ulaval.glo4002.consulate.domain.hearing;

import java.math.BigDecimal;
import java.util.List;

import ca.ulaval.glo4002.consulate.domain.dimensions.HomeDimension;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneEntryType;

public record CrossingReport(
        HomeDimension dimension,
        LaneEntryType lane,
        int entryQuota,
        int quotaUsed,
        int quotaLost,
        List<String> boardedTravellers,
        BigDecimal crossingFee,
        FeeUnit feeUnit,
        BigDecimal feePerUnit,
        BigDecimal collected) {

    public CrossingReport {
        boardedTravellers = List.copyOf(boardedTravellers);
    }
}
