package ca.ulaval.glo4002.inn.domain.staff.policy.kitchen;

import java.util.List;

import ca.ulaval.glo4002.inn.domain.staff.Employee;
import ca.ulaval.glo4002.inn.domain.staff.dispatch.FreshnessDispatch;
import ca.ulaval.glo4002.inn.domain.staff.dispatch.ServiceDispatch;

public interface KitchenPolicyStrategy {

    void assignStaff(FreshnessDispatch freshnessDispatch, ServiceDispatch serviceDispatch,
            List<Employee> availableEmployees);

    KitchenPolicyTypes getKitchenPolicyType();
}
