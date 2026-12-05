package ca.ulaval.glo4002.inn.domain.staff.policy.staffing;

public class StaffingPolicyFactory {

    public StaffingStrategy createStaffingStrategy(StaffingPolicyTypes staffingPolicy) {
        return switch (staffingPolicy) {
            case KITCHEN_FIRST -> new KitchenFirstStrategy();
            case HOUSEKEEPING_FIRST -> new HouseKeepingFirstStrategy();
        };
    }
}
