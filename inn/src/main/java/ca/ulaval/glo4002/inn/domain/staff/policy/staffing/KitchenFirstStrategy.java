package ca.ulaval.glo4002.inn.domain.staff.policy.staffing;

import java.util.List;

import ca.ulaval.glo4002.inn.domain.staff.Employee;
import ca.ulaval.glo4002.inn.domain.staff.dispatch.HousekeepingDispatch;
import ca.ulaval.glo4002.inn.domain.staff.dispatch.KitchenDispatch;

public class KitchenFirstStrategy implements StaffingStrategy {

    @Override
    public void assignStaff(HousekeepingDispatch housekeepingDispatch, KitchenDispatch kitchenDispatch,
            List<Employee> availableEmployees) {
        kitchenDispatch.assign(availableEmployees);
        housekeepingDispatch.assign(availableEmployees);
    }

    @Override
    public StaffingPolicyTypes getStaffingPolicy() {
        return StaffingPolicyTypes.KITCHEN_FIRST;
    }
}
