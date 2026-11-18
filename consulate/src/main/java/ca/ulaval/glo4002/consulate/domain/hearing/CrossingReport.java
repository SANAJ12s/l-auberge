package ca.ulaval.glo4002.consulate.domain.hearing;

import java.util.List;

import ca.ulaval.glo4002.consulate.domain.Piece;
import ca.ulaval.glo4002.consulate.domain.dimensions.HomeDimension;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.FeeUnit;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneEntryType;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.strategy.LaneStrategy;

public record CrossingReport(
        HomeDimension dimension,
        LaneEntryType lane,
        int entryQuota,
        int quotaUsed,
        int quotaLost,
        List<String> boardedTravellers,
        Piece crossingFee,
        FeeUnit feeUnit,
        Piece feePerUnit,
        Piece collected) {

    public CrossingReport {
        boardedTravellers = List.copyOf(boardedTravellers);
    }
}
