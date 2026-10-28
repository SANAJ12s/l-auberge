package ca.ulaval.glo4002.inn.domain.staff;

public enum StaffingPolicy {

    HOUSEKEEPING_FIRST,
    KITCHEN_FIRST,
    INVALID;

    public static StaffingPolicy fromString(String value) {
        for (StaffingPolicy policy : StaffingPolicy.values()) {
            if (policy.toString().equalsIgnoreCase(value)) {
                return policy;
            }
        }
        return StaffingPolicy.INVALID;
    }
}
