package ca.ulaval.glo4002.inn.domain.staff;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import ca.ulaval.glo4002.inn.domain.lastNightSummary.ShiftSummary;
import ca.ulaval.glo4002.inn.domain.species.NonMetamorphableSpecies;
import ca.ulaval.glo4002.inn.domain.staff.dispatch.*;
import ca.ulaval.glo4002.inn.domain.staff.policy.staffing.StaffingStrategy;
import ca.ulaval.glo4002.inn.domain.travellers.Travellers;

// probleme nom...
// définir clairement responsabilités !! post-it !
public class Staff {
    // pas besoin generique, pas de probleme a savoir exactement quoi assigner
    // juste ici si rajoute autre service donc degat minime
    private final List<Employee> employees;
    private ShiftSummary currentShift;
    private final List<Workplace> workplaces = new ArrayList<>();
    private final DispatchFactory dispatchFactory = new DispatchFactory();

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

    public void addWorkplace(Workplace workplace) {
        if (!workplaces.contains(workplace)) {
            workplaces.add(workplace);
        }
    }

    public void establishShift(StaffingStrategy staffingStrategy, Travellers travellers, int night) {
        List<String> exhausted = startNight();
        List<Employee> available = availableByName();

        List<Dispatch> dispatches = createDispatches(travellers, night);
        staffingStrategy.assignStaff(List.copyOf(dispatches), available);
        ShiftReport report = collectReports(dispatches);

        List<String> resting = namesOf(available);
        employees.forEach(Employee::endNight);
        currentShift = summarize(staffingStrategy, report, resting, exhausted);
    }

    private List<String> startNight() {
        employees.forEach(Employee::startNight);
        return namesOf(employees.stream().filter(Employee::isExhausted).toList());
    }

    private List<Dispatch> createDispatches(Travellers travellers, int night) {
        return workplaces.stream()
                .map(workplace -> dispatchFactory.create(workplace, travellers, night))
                .toList();
    }

    private ShiftReport collectReports(List<Dispatch> dispatches) {
        ShiftReport report = new ShiftReport();
        dispatches.forEach(dispatch -> dispatch.reportTo(report));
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
