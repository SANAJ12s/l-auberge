package ca.ulaval.glo4002.consulate.domain.dimensions.lanes;

import java.util.ArrayList;
import java.util.List;

import ca.ulaval.glo4002.consulate.domain.Piece;
import ca.ulaval.glo4002.consulate.domain.dimensions.HomeDimension;
import ca.ulaval.glo4002.consulate.domain.files.PassageFile;

public enum LaneEntryType {
    // un fichier par type ! classe dédié ! enum -> response api etc.
    PORTAL (false),
    CURRENT (false),
    CONVOY(true);

    private final boolean hasDepartureThreshold;

    LaneEntryType(boolean hasDepartureThreshold) {
        this.hasDepartureThreshold = hasDepartureThreshold;
    }

    public boolean hasDepartureThreshold() {
        return hasDepartureThreshold;
    }

    public static LaneEntryType fromString(String value) {
        for (LaneEntryType laneEntryType : LaneEntryType.values()) {
            if (laneEntryType.toString().equalsIgnoreCase(value)) {
                return laneEntryType;
            }
        }
        return null;
    }
    }
//    INVALID {
//        @Override
//        public List<PassageFile> selectBoardedFiles(List<PassageFile> readyToBoard, EntryRules entryRules) {
//            throw new IllegalStateException(INVALID_LANE_MESSAGE);
//        }
//
//        @Override
//        public int calculateQuotaUsed(List<PassageFile> boardedFiles) {
//            throw new IllegalStateException(INVALID_LANE_MESSAGE);
//        }
//
//        @Override
//        public Piece calculatePayment(PassageFile file, Piece feePerUnit) {
//            throw new IllegalStateException(INVALID_LANE_MESSAGE);
//        }
//
//        @Override
//        public FeeUnit getFeeUnit() {
//            throw new IllegalStateException(INVALID_LANE_MESSAGE);
//        }
//
//        @Override
//        public Integer calculateDepartureThreshold(EntryRules entryRules) {
//            return null;
//        }
//    };

//    private static final String INVALID_LANE_MESSAGE = "Invalid lane";
//
//    public static LaneEntryType fromString(String string) {
//        for (LaneEntryType laneEntryType : LaneEntryType.values()) {
//            if (laneEntryType.name().equalsIgnoreCase(string)) {
//                return laneEntryType;
//            }
//        }
//        return INVALID;
//    }



