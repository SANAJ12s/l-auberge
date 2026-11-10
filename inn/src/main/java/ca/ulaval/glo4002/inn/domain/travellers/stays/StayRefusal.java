package ca.ulaval.glo4002.inn.domain.travellers.stays;

public enum StayRefusal {

    NO_COMPATIBLE_ROOM,
    ALREADY_STAYING,
    INVALID;

    public static StayRefusal fromString(String reason) {
        for (StayRefusal refusalReason : StayRefusal.values()) {
            if (reason.equalsIgnoreCase(refusalReason.toString())) {
                return refusalReason;
            }
        }
        return StayRefusal.INVALID;
    }
}
