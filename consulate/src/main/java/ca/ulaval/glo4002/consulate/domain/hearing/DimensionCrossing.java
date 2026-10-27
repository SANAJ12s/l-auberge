package ca.ulaval.glo4002.consulate.domain.hearing;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import ca.ulaval.glo4002.consulate.domain.dimensions.HomeDimension;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.EntryRules;
import ca.ulaval.glo4002.consulate.domain.files.PassageFile;

public class DimensionCrossing {

    private static final int MONETARY_SCALE = 2;

    private final HomeDimension dimension;
    private final EntryRules entryRules;

    public DimensionCrossing(HomeDimension dimension, EntryRules entryRules) {
        this.dimension = dimension;
        this.entryRules = entryRules;
    }

    public CrossingReport execute(List<PassageFile> readyToBoard, int hearingNumber) {
        List<PassageFile> boardedFiles = readyToBoard.stream()
                .limit(entryRules.getEntryQuota())
                .toList();
        BigDecimal feePerTraveller = calculateFeePerTraveller(boardedFiles.size());

        boardTravellers(boardedFiles, hearingNumber, feePerTraveller);

        int quotaUsed = boardedFiles.size();
        return new CrossingReport(
                dimension,
                entryRules.getEntryQuota(),
                quotaUsed,
                entryRules.getEntryQuota() - quotaUsed,
                boardedFiles.stream().map(PassageFile::getExistenceNumber).toList(),
                entryRules.getCrossingFee(),
                feePerTraveller,
                calculateCollectedAmount(feePerTraveller, quotaUsed));
    }

    private BigDecimal calculateFeePerTraveller(int travellerCount) {
        if (travellerCount == 0) {
            return null;
        }
        return entryRules.getCrossingFee()
                .divide(BigDecimal.valueOf(travellerCount), MONETARY_SCALE, RoundingMode.HALF_EVEN);
    }

    private void boardTravellers(
            List<PassageFile> boardedFiles,
            int hearingNumber,
            BigDecimal feePerTraveller) {
        boardedFiles.forEach(file -> file.markAsBoarded(hearingNumber, feePerTraveller));
    }

    private BigDecimal calculateCollectedAmount(BigDecimal feePerTraveller, int travellerCount) {
        if (feePerTraveller == null) {
            return null;
        }
        return feePerTraveller.multiply(BigDecimal.valueOf(travellerCount));
    }
}
