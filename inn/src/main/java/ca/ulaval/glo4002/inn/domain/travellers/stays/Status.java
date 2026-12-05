package ca.ulaval.glo4002.inn.domain.travellers.stays;

public enum Status {

    BOOKED,
    ACTIVE,
    ENDED,
    REFUSED;

    public static Status fromString(String value) {
        for (Status status : Status.values()) {
            if (status.toString().equalsIgnoreCase(value)) {
                return status;
            }
        }
        return null;
    }
}
