package ca.ulaval.glo4002.inn.domain.rooms.settings;

public enum Status {

    BOOKED,
    ACTIVE,
    ENDED,
    REFUSED,
    INVALID;

    public static Status fromString(String value) {
        for (Status status : Status.values()) {
            if (status.toString().equalsIgnoreCase(value)) {
                return status;
            }
        }
        return Status.INVALID;
    }
}
