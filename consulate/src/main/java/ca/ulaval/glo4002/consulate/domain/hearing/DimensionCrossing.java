package ca.ulaval.glo4002.consulate.domain.hearing;

import java.math.BigDecimal;
import java.util.List;

import ca.ulaval.glo4002.consulate.domain.Piece;
import ca.ulaval.glo4002.consulate.domain.dimensions.HomeDimension;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.EntryRules;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneEntryType;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.strategy.LaneStrategy;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.strategy.LaneStrategyFactory;
import ca.ulaval.glo4002.consulate.domain.files.PassageFile;

public class DimensionCrossing {

    private final HomeDimension dimension;
    private final LaneStrategy laneStrategy;
    private final LaneEntryType laneEntryType;
    private final EntryRules entryRules;

    public DimensionCrossing(HomeDimension dimension, LaneEntryType laneEntryType, EntryRules entryRules) {
        this.dimension = dimension;
        this.laneEntryType = laneEntryType;
        this.entryRules = entryRules;
        this.laneStrategy = new LaneStrategyFactory().createLaneStrategy(laneEntryType);
    }

    public CrossingReport execute(List<PassageFile> readyToBoard, int hearingNumber) {
        List<PassageFile> boardedFiles = laneStrategy.selectBoardedFiles(readyToBoard, entryRules);

        int quotaUsed = laneStrategy.calculateQuotaUsed(boardedFiles);

        Piece feePerUnit = calculateFeePerUnit(quotaUsed);
        Piece collected = boardTravellers(boardedFiles, hearingNumber, feePerUnit);

        return new CrossingReport(dimension, laneEntryType, entryRules.entryQuota(), quotaUsed,
                entryRules.entryQuota() - quotaUsed,
                boardedFiles.stream()
                        .map(PassageFile::getExistenceNumber)
                        .toList(),
                entryRules.crossingFee(), laneStrategy.getFeeUnit(), feePerUnit, collected);
    }

    private Piece calculateFeePerUnit(int quotaUsed) {
        if (quotaUsed == 0) {
            return null;
        }

        return entryRules.crossingFee().divideBy(quotaUsed);
    }

    private Piece boardTravellers(List<PassageFile> boardedFiles, int hearingNumber, Piece feePerUnit) {
        if (boardedFiles.isEmpty()) {
            return null;
        }

        Piece collected = new Piece(BigDecimal.ZERO);
        for (PassageFile file : boardedFiles) {
            Piece payment = laneStrategy.calculatePayment(file, feePerUnit);
            file.markAsBoarded(hearingNumber, payment);
            collected = collected.add(payment);
        }
        return collected;
    }
}
