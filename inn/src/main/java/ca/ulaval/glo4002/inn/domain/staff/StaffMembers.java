package ca.ulaval.glo4002.inn.domain.staff;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import ca.ulaval.glo4002.inn.domain.lastNightSummary.ShiftSummary;
import ca.ulaval.glo4002.inn.domain.species.StaffSpecies;
import ca.ulaval.glo4002.inn.domain.staff.dispatch.HousekeepingDispatch;
import ca.ulaval.glo4002.inn.domain.staff.dispatch.HousekeepingSite;
import ca.ulaval.glo4002.inn.domain.staff.dispatch.KitchenDispatch;
import ca.ulaval.glo4002.inn.domain.staff.dispatch.KitchenSupply;
import ca.ulaval.glo4002.inn.domain.staff.dispatch.ShiftReport;
import ca.ulaval.glo4002.inn.domain.staff.policy.staffing.StaffingStrategy;
import ca.ulaval.glo4002.inn.domain.travellers.TravellerRegistery;

public class StaffMembers {

    private final List<Employee> employees;
    private ShiftSummary currentShift;

    public StaffMembers() {
        this.employees = new ArrayList<>();
    }

    public StaffMembers(List<Employee> employees) {
        this.employees = new ArrayList<>(employees);
    }

    public void hire(String staffName, StaffSpecies species) {
        if (!employeeAlreadyExists(staffName)) {
            employees.add(new Employee(staffName, species));
        }
    }

    public void establishShift(StaffingStrategy staffingStrategy, HousekeepingSite housekeepingSite,
                               KitchenSupply kitchenSupply, TravellerRegistery travellerRegistery, int night) {
        List<String> exhausted = startNight();
        List<Employee> available = availableByName();

        HousekeepingDispatch housekeepingDispatch = new HousekeepingDispatch(housekeepingSite, night);
        KitchenDispatch kitchenDispatch = new KitchenDispatch(kitchenSupply, travellerRegistery, night);
        staffingStrategy.assignStaff(housekeepingDispatch, kitchenDispatch, available);

        ShiftReport report = collectReports(housekeepingDispatch, kitchenDispatch);
        List<String> resting = namesOf(available);
        employees.forEach(Employee::endNight);
        currentShift = summarize(staffingStrategy, report, resting, exhausted);
    }

    private List<String> startNight() {
        employees.forEach(Employee::startNight);
        return namesOf(employees.stream().filter(Employee::isExhausted).toList());
    }

    private ShiftReport collectReports(HousekeepingDispatch housekeepingDispatch, KitchenDispatch kitchenDispatch) {
        ShiftReport report = new ShiftReport();
        housekeepingDispatch.reportTo(report);
        kitchenDispatch.reportTo(report);
        return report;
    }

    private ShiftSummary summarize(StaffingStrategy staffingStrategy, ShiftReport report, List<String> resting,
            List<String> exhausted) {
        return new ShiftSummary(staffingStrategy.getStaffingPolicy(), report.kitchenPolicy(),
                report.houseKeepers(), resting, exhausted);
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
