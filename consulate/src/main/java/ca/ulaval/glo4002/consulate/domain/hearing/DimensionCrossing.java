package ca.ulaval.glo4002.consulate.domain.hearing;

import java.math.BigDecimal;
import java.util.List;

import ca.ulaval.glo4002.consulate.domain.Piece;
import ca.ulaval.glo4002.consulate.domain.dimensions.HomeDimension;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.EntryRules;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.Lane;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneEntryType;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.strategy.LaneStrategy;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.strategy.LaneStrategyFactory;
import ca.ulaval.glo4002.consulate.domain.files.PassageFile;

public class DimensionCrossing {

    private final HomeDimension dimension;
    private final Lane lane;
    private final LaneStrategy laneStrategy;
    private final EntryRules entryRules;

    public DimensionCrossing(HomeDimension dimension, Lane lane) {
        this.dimension = dimension;
        this.lane = lane;
        this.laneStrategy = new LaneStrategyFactory().createLaneStrategy(lane.getLaneEntryType());
        this.entryRules = lane.getEntryRules();
    }

    public CrossingReport execute(List<PassageFile> readyToBoard, int hearingNumber) {
        List<PassageFile> boardedFiles = selectDepartingFiles(readyToBoard);

        int quotaUsed = laneStrategy.calculateQuotaUsed(boardedFiles);

        Piece feePerUnit = calculateFeePerUnit(quotaUsed);
        Piece collected = boardTravellers(boardedFiles, hearingNumber, feePerUnit);

        return new CrossingReport(dimension, lane.getLaneEntryType(), entryRules.entryQuota(), quotaUsed,
                entryRules.entryQuota() - quotaUsed,
                boardedFiles.stream()
                        .map(PassageFile::getExistenceNumber)
                        .toList(),
                entryRules.crossingFee(), laneStrategy.getFeeUnit(), feePerUnit, collected);
    }

    private List<PassageFile> selectDepartingFiles(List<PassageFile> readyToBoard) {
        List<PassageFile> selectedFiles = laneStrategy.selectBoardedFiles(readyToBoard, entryRules);

        if (!lane.allowsDeparture(laneStrategy.calculateQuotaUsed(selectedFiles))) {
            return List.of();
        }
        return selectedFiles;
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
