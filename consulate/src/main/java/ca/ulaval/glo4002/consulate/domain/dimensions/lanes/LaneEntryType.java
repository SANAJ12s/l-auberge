package ca.ulaval.glo4002.consulate.domain.dimensions.lanes;

public enum LaneEntryType {

    PORTAL,
    CURRENT,
    CONVOY,
    INVALID;

    public static LaneEntryType fromString(String string) {
        for (LaneEntryType laneEntryType : LaneEntryType.values()) {
            if (laneEntryType.name().equalsIgnoreCase(string)) {
                return laneEntryType;
            }
        }
        return INVALID;
    }
}
