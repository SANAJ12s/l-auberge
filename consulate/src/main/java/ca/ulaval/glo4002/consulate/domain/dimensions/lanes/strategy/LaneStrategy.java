package ca.ulaval.glo4002.consulate.domain.dimensions.lanes.strategy;

import java.util.List;

import ca.ulaval.glo4002.consulate.domain.Piece;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.EntryRules;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.FeeUnit;
import ca.ulaval.glo4002.consulate.domain.files.PassageFile;

public interface LaneStrategy {

    List<PassageFile> selectBoardedFiles(List<PassageFile> readyToBoard, EntryRules entryRules);

    int calculateQuotaUsed(List<PassageFile> boardedFiles);

    Piece calculatePayment(PassageFile file, Piece feePerUnit);

    FeeUnit getFeeUnit();

}
