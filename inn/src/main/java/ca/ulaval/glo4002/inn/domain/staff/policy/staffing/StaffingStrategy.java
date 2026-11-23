package ca.ulaval.glo4002.inn.domain.staff.policy.staffing;

import java.util.Comparator;
import java.util.List;

import ca.ulaval.glo4002.inn.domain.staff.Employee;
import ca.ulaval.glo4002.inn.domain.staff.Post;
import ca.ulaval.glo4002.inn.domain.staff.dispatch.Assignable;

public interface StaffingStrategy {

    List<Post> postOrder();

    StaffingPolicyTypes getStaffingPolicy();

    default void assignStaff(List<Assignable> assignables, List<Employee> availableEmployees) {
        assignables.stream()
                .sorted(Comparator.comparingInt(this::priorityOf))
                .forEach(assignable -> assignable.assign(availableEmployees));
    }

    private int priorityOf(Assignable assignable) {
        int priority = postOrder().indexOf(assignable.post());
        return priority == -1 ? Integer.MAX_VALUE : priority;
    }
}
