package ca.ulaval.glo4002.consulate.domain.dimensions.lanes.strategy;

import ca.ulaval.glo4002.consulate.domain.Piece;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.EntryRules;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.FeeUnit;
import ca.ulaval.glo4002.consulate.domain.files.PassageFile;

import java.util.List;

public class ConvoyLaneStrategy implements LaneStrategy {
    @Override
    public List<PassageFile> selectBoardedFiles(List<PassageFile> readyToBoard, EntryRules entryRules) {
        return readyToBoard.stream()
                .limit(entryRules.entryQuota())
                .toList();
    }

    @Override
    public int calculateQuotaUsed(List<PassageFile> boardedFiles) {
        return boardedFiles.size();
    }

    @Override
    public Piece calculatePayment(PassageFile file, Piece feePerUnit) {
        return feePerUnit;
    }

    @Override
    public FeeUnit getFeeUnit() {
        return FeeUnit.PER_TRAVELLER;
    }


}
