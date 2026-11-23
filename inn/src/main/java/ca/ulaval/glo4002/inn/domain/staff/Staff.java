package ca.ulaval.glo4002.inn.domain.staff;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import ca.ulaval.glo4002.inn.domain.lastNightSummary.ShiftSummary;
import ca.ulaval.glo4002.inn.domain.pantry.Pantry;
import ca.ulaval.glo4002.inn.domain.rooms.Rooms;
import ca.ulaval.glo4002.inn.domain.species.NonMetamorphableSpecies;
import ca.ulaval.glo4002.inn.domain.staff.dispatch.HousekeepingDispatch;
import ca.ulaval.glo4002.inn.domain.staff.dispatch.KitchenDispatch;
import ca.ulaval.glo4002.inn.domain.staff.policy.staffing.StaffingStrategy;
import ca.ulaval.glo4002.inn.domain.travellers.Travellers;

public class Staff {

    private final List<Employee> employees;
    private ShiftSummary currentShift;

    public Staff() {
        this.employees = new ArrayList<>();
    }

    public Staff(List<Employee> employees) {
        this.employees = new ArrayList<>(employees);
    }

    public void hire(String staffName, NonMetamorphableSpecies species) {
        if (!employeeAlreadyExists(staffName)) {
            employees.add(new Employee(staffName, species));
        }
    }

    // pas passer pantry complet -> pantry summary
    public void establishShift(StaffingStrategy staffingStrategy, Rooms rooms, Pantry pantry, Travellers travellers,
            int night) {
        employees.forEach(Employee::startNight);
        List<String> exhausted = namesOf(employees.stream().filter(Employee::isExhausted).toList());
        List<Employee> available = availableByName();

        HousekeepingDispatch housekeeping = new HousekeepingDispatch(rooms);
        KitchenDispatch kitchen = new KitchenDispatch(pantry, travellers, night);
        staffingStrategy.assignStaff(housekeeping, kitchen, available);

        List<String> resting = namesOf(available);
        employees.forEach(Employee::endNight);
        currentShift = new ShiftSummary(staffingStrategy.getStaffingPolicy(), kitchen.getKitchenPolicy(),
                housekeeping.getHouseKeepers(),
                resting, exhausted);
    }

    public ShiftSummary getCurrentShift() {
        return currentShift;
    }

    public List<Employee> getEmployees() {
        return List.copyOf(employees);
    }

    private boolean employeeAlreadyExists(String staffName) {
        return employees.stream().anyMatch(employee -> employee.getName().equals(staffName));
    }

    private List<Employee> availableByName() {
        return employees.stream()
                .filter(employee -> !employee.isExhausted())
                .sorted(Comparator.comparing(Employee::getName))
                .collect(Collectors.toCollection(ArrayList::new));
    }

    private List<String> namesOf(List<Employee> members) {
        return members.stream().map(Employee::getName).sorted().toList();
    }
}
