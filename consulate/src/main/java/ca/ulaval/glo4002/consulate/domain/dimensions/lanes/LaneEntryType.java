package ca.ulaval.glo4002.consulate.domain.dimensions.lanes;

public enum LaneEntryType {

    PORTAL,
    CURRENT,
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
