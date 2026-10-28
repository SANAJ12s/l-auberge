package ca.ulaval.glo4002.consulate.domain.dimensions.lanes;

public enum LaneStatus {

    SERVED,
    CLOSED,
    INVALID;

    private static LaneStatus fromString(String string) {
        for (LaneStatus laneStatus : LaneStatus.values()) {
            if (laneStatus.name().equalsIgnoreCase(string)) {
                return laneStatus;
            }
        }
        return INVALID;
    }
}
