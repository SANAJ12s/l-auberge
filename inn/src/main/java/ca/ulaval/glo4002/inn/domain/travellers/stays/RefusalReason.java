package ca.ulaval.glo4002.inn.domain.travellers.stays;

public enum RefusalReason {

    NO_COMPATIBLE_ROOM,
    ALREADY_STAYING,
    INVALID;

    public static RefusalReason fromString(String reason) {
        for (RefusalReason ref : RefusalReason.values()) {
            if (reason.equalsIgnoreCase(ref.toString())) {
                return ref;
            }
        }
        return RefusalReason.INVALID;
    }
}
