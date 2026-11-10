package ca.ulaval.glo4002.consulate.domain.hearing;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import ca.ulaval.glo4002.consulate.domain.Piece;
import ca.ulaval.glo4002.consulate.domain.dimensions.HomeDimension;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.EntryRules;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneEntryType;
import ca.ulaval.glo4002.consulate.domain.files.PassageFile;

public class DimensionCrossing {

    private final HomeDimension dimension;
    private final LaneEntryType lane;
    private final EntryRules entryRules;

    public DimensionCrossing(HomeDimension dimension, LaneEntryType lane, EntryRules entryRules) {
        this.dimension = dimension;
        this.lane = lane;
        this.entryRules = entryRules;
    }

    public CrossingReport execute(List<PassageFile> readyToBoard, int hearingNumber) {
        List<PassageFile> boardedFiles = selectBoardedFiles(readyToBoard);

        int quotaUsed = calculateQuotaUsed(boardedFiles);

        Piece feePerUnit = calculateFeePerUnit(quotaUsed);
        Piece collected = boardTravellers(boardedFiles, hearingNumber, feePerUnit);
        FeeUnit feeUnit = getFeeUnit();

        return new CrossingReport(dimension, lane, entryRules.getEntryQuota(), quotaUsed,
                entryRules.getEntryQuota() - quotaUsed,
                boardedFiles.stream()
                        .map(PassageFile::getExistenceNumber)
                        .toList(),
                entryRules.getCrossingFee(), feeUnit, feePerUnit, collected);
    }

    private Piece calculateFeePerUnit(int quotaUsed) {
        if (quotaUsed == 0) {
            return null;
        }

        return entryRules.getCrossingFee().divideBy(quotaUsed);
    }

    private Piece boardTravellers(List<PassageFile> boardedFiles, int hearingNumber, Piece feePerUnit) {
        if (boardedFiles.isEmpty()) {
            return null;
        }

        Piece collected = new Piece(BigDecimal.ZERO);
        for (PassageFile file : boardedFiles) {
            Piece payment = calculatePayment(file, feePerUnit);
            file.markAsBoarded(hearingNumber, payment);
            collected = collected.add(payment);
        }
        return collected;
    }

    private Piece calculatePayment(PassageFile file, Piece feePerUnit) {
        if (lane == LaneEntryType.CURRENT) {
            return feePerUnit.multiply(file.getMassKg());
        }
        return feePerUnit;
    }

    private FeeUnit getFeeUnit() {
        return switch (lane) {
            case CURRENT -> FeeUnit.PER_KG;
            case PORTAL, CONVOY -> FeeUnit.PER_TRAVELLER;
            default -> throw new IllegalStateException("Invalid lane");
        };
    }

    private List<PassageFile> selectBoardedFiles(List<PassageFile> readyToBoard) {
        if (lane == LaneEntryType.PORTAL) {
            return readyToBoard.stream()
                    .limit(entryRules.getEntryQuota())
                    .toList();
        }

        if (lane == LaneEntryType.CONVOY) {
            int capacity = entryRules.getEntryQuota();
            if (capacity == 0) {
                return List.of();
            }

            List<PassageFile> selectedFiles = readyToBoard.stream().limit(capacity).toList();

            int minimumTravellers = Math.max(1, (capacity + 1) / 2);

            if (selectedFiles.size() < minimumTravellers) {
                return List.of();
            }
            return selectedFiles;
        }

        List<PassageFile> boardedFiles = new ArrayList<>();

        int quotaUsed = 0;
        for (PassageFile file : readyToBoard) {
            if (quotaUsed + file.getMassKg() <= entryRules.getEntryQuota()) {
                boardedFiles.add(file);
                quotaUsed += file.getMassKg();
            }
        }
        return boardedFiles;
    }

    private int calculateQuotaUsed(List<PassageFile> boardedFiles) {
        if (lane == LaneEntryType.CURRENT) {
            return boardedFiles.stream()
                    .mapToInt(PassageFile::getMassKg)
                    .sum();
        }

        return boardedFiles.size();
    }
}
