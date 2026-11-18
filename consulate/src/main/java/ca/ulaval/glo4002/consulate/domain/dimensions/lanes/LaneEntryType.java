package ca.ulaval.glo4002.consulate.domain.dimensions.lanes;

import java.util.ArrayList;
import java.util.List;

import ca.ulaval.glo4002.consulate.domain.Piece;
import ca.ulaval.glo4002.consulate.domain.dimensions.HomeDimension;
import ca.ulaval.glo4002.consulate.domain.files.PassageFile;

public enum LaneEntryType {
    // un fichier par type ! classe dédié ! enum -> response api etc.
    PORTAL,
    CURRENT ,
    CONVOY;

    public static LaneEntryType fromString(String value) {
        for (LaneEntryType laneEntryType : LaneEntryType.values()) {
            if (laneEntryType.toString().equalsIgnoreCase(value)) {
                return laneEntryType;
            }
        }
        return null;
    }
}




