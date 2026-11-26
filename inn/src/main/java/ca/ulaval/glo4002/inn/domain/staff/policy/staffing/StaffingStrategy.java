package ca.ulaval.glo4002.inn.domain.staff.policy.staffing;

import java.util.List;

import ca.ulaval.glo4002.inn.domain.staff.Employee;
import ca.ulaval.glo4002.inn.domain.staff.dispatch.HousekeepingDispatch;
import ca.ulaval.glo4002.inn.domain.staff.dispatch.KitchenDispatch;

public interface StaffingStrategy {

    void assignStaff(HousekeepingDispatch housekeepingDispatch, KitchenDispatch kitchenDispatch,
            List<Employee> availableEmployees);

    StaffingPolicyTypes getStaffingPolicy();
}
