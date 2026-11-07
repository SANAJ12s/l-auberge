package ca.ulaval.glo4002.inn.domain.staff;

import java.util.Comparator;
import java.util.List;

import ca.ulaval.glo4002.inn.domain.lastNightSummary.Shift;
import ca.ulaval.glo4002.inn.domain.pantry.Pantry;
import ca.ulaval.glo4002.inn.domain.rooms.Rooms;
import ca.ulaval.glo4002.inn.domain.travellers.Travellers;

public class EmployeeDispatcher {

    public Shift establishShift(StaffingPolicy policy, Staff staff, Rooms rooms, Pantry pantry,
            Travellers travellers, int night) {
        staff.forEach(Employee::startNight);
        List<String> exhausted = namesOf(staff.stream().filter(Employee::isExhausted).toList());
        List<Employee> available = availableByName(staff);

        HousekeepingDispatch housekeeping = new HousekeepingDispatch(rooms);
        KitchenDispatch kitchen = new KitchenDispatch(pantry, travellers, night);
        for (Dispatch dispatch : policy.order(housekeeping, kitchen)) {
            dispatch.assign(available);
        }

        List<String> resting = namesOf(available);
        staff.forEach(Employee::endNight);

        StaffingPolicy staffingPolicy = policy == StaffingPolicy.INVALID ? null : policy;
        return new Shift(staffingPolicy, kitchen.getFreshnessPolicy(), housekeeping.getHouseKeepers(), List.of(),
                resting, exhausted);
    }

    private List<Employee> availableByName(Staff staff) {
        List<Employee> available = staff.getAvailableEmployees();
        available.sort(Comparator.comparing(Employee::getName));
        return available;
    }

    private List<String> namesOf(List<Employee> employees) {
        return employees.stream().map(Employee::getName).sorted().toList();
    }
}
