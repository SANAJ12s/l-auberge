package ca.ulaval.glo4002.inn.domain.staff.policy.kitchen;

import java.util.List;

import ca.ulaval.glo4002.inn.domain.staff.Employee;
import ca.ulaval.glo4002.inn.domain.staff.dispatch.FreshnessDispatch;
import ca.ulaval.glo4002.inn.domain.staff.dispatch.ServiceDispatch;

public class FreshnessFirstStrategy implements KitchenPolicyStrategy {

    @Override
    public void assignStaff(FreshnessDispatch freshnessDispatch, ServiceDispatch serviceDispatch,
            List<Employee> availableEmployees) {
        freshnessDispatch.assign(availableEmployees);
        serviceDispatch.assign(availableEmployees);
    }

    @Override
    public KitchenPolicyTypes getKitchenPolicyType() {
        return KitchenPolicyTypes.FRESHNESS_FIRST;
    }
}
