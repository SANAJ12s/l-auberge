package ca.ulaval.glo4002.inn.domain.travellers.stays;

public enum RefusalReason {

    NO_COMPATIBLE_ROOM,
    ALREADY_STAYING,
    INVALID;

    public static RefusalReason fromString(String reason) {
        for (RefusalReason refusalReason : RefusalReason.values()) {
            if (reason.equalsIgnoreCase(refusalReason.toString())) {
                return refusalReason;
            }
        }
        return RefusalReason.INVALID;
    }
}
