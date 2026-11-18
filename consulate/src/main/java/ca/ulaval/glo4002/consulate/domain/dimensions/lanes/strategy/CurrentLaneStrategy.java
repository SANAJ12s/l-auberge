package ca.ulaval.glo4002.consulate.domain.dimensions.lanes.strategy;

import ca.ulaval.glo4002.consulate.domain.Piece;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.EntryRules;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.FeeUnit;
import ca.ulaval.glo4002.consulate.domain.files.PassageFile;

import java.util.ArrayList;
import java.util.List;

public class CurrentLaneStrategy implements LaneStrategy {
    @Override
    public List<PassageFile> selectBoardedFiles(List<PassageFile> readyToBoard, EntryRules entryRules) {
        List<PassageFile> boardedFiles = new ArrayList<>();

        int quotaUsed = 0;
        for (PassageFile file : readyToBoard) {
            if (quotaUsed + file.getMassKg() <= entryRules.entryQuota()) {
                boardedFiles.add(file);
                quotaUsed += file.getMassKg();
            }
        }
        return boardedFiles;
    }

    @Override
    public int calculateQuotaUsed(List<PassageFile> boardedFiles) {
        return boardedFiles.stream()
                .mapToInt(PassageFile::getMassKg)
                .sum();
    }

    @Override
    public Piece calculatePayment(PassageFile file, Piece feePerUnit) {
        return feePerUnit.multiply(file.getMassKg());
    }

    @Override
    public FeeUnit getFeeUnit() {
        return FeeUnit.PER_KG;
    }


}
