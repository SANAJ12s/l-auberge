package ca.ulaval.glo4002.inn.domain.staff.policy.staffing;

public enum StaffingPolicyTypes {

    HOUSEKEEPING_FIRST(),
    KITCHEN_FIRST();

    public static StaffingPolicyTypes fromString(String value) {
        for (StaffingPolicyTypes policy : StaffingPolicyTypes.values()) {
            if (policy.toString().equalsIgnoreCase(value)) {
                return policy;
            }
        }
        return null;
    }
}
