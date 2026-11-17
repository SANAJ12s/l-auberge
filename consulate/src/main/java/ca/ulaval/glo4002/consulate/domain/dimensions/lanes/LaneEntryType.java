package ca.ulaval.glo4002.consulate.domain.dimensions.lanes;

import java.util.ArrayList;
import java.util.List;

import ca.ulaval.glo4002.consulate.domain.Piece;
import ca.ulaval.glo4002.consulate.domain.files.PassageFile;

public enum LaneEntryType {
    // un fichier par type ! classe dédié ! enum -> response api etc.
    PORTAL {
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

        @Override
        public Integer calculateDepartureThreshold(EntryRules entryRules) {
            return null;
        }
    },
    CURRENT {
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

        @Override
        public Integer calculateDepartureThreshold(EntryRules entryRules) {
            return null;
        }
    },
    CONVOY {
        @Override
        public List<PassageFile> selectBoardedFiles(List<PassageFile> readyToBoard, EntryRules entryRules) {
            List<PassageFile> selectedFiles = readyToBoard.stream()
                    .limit(entryRules.entryQuota())
                    .toList();

            if (selectedFiles.size() < calculateDepartureThreshold(entryRules)) {
                return List.of();
            }
            return selectedFiles;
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

        @Override
        public Integer calculateDepartureThreshold(EntryRules entryRules) {
            int entryQuota = entryRules.entryQuota();
            int halfQuota = entryQuota / 2;
            if (entryQuota % 2 != 0) {
                halfQuota++;
            }

            return halfQuota;
        }
    },
    INVALID {
        @Override
        public List<PassageFile> selectBoardedFiles(List<PassageFile> readyToBoard, EntryRules entryRules) {
            throw new IllegalStateException(INVALID_LANE_MESSAGE);
        }

        @Override
        public int calculateQuotaUsed(List<PassageFile> boardedFiles) {
            throw new IllegalStateException(INVALID_LANE_MESSAGE);
        }

        @Override
        public Piece calculatePayment(PassageFile file, Piece feePerUnit) {
            throw new IllegalStateException(INVALID_LANE_MESSAGE);
        }

        @Override
        public FeeUnit getFeeUnit() {
            throw new IllegalStateException(INVALID_LANE_MESSAGE);
        }

        @Override
        public Integer calculateDepartureThreshold(EntryRules entryRules) {
            return null;
        }
    };

    private static final String INVALID_LANE_MESSAGE = "Invalid lane";

    public static LaneEntryType fromString(String string) {
        for (LaneEntryType laneEntryType : LaneEntryType.values()) {
            if (laneEntryType.name().equalsIgnoreCase(string)) {
                return laneEntryType;
            }
        }
        return INVALID;
    }

    public abstract List<PassageFile> selectBoardedFiles(List<PassageFile> readyToBoard, EntryRules entryRules);

    public abstract int calculateQuotaUsed(List<PassageFile> boardedFiles);

    public abstract Piece calculatePayment(PassageFile file, Piece feePerUnit);

    public abstract FeeUnit getFeeUnit();

    public abstract Integer calculateDepartureThreshold(EntryRules entryRules);
}
