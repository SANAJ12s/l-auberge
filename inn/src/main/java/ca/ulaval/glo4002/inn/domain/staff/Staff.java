package ca.ulaval.glo4002.inn.domain.staff;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import ca.ulaval.glo4002.inn.domain.rooms.settings.Ambiance;
import ca.ulaval.glo4002.inn.domain.travellers.Species;

public class Staff {

    ArrayList<Employee> employees = new ArrayList<>();

    public void addEmployee(String staffName, Species species) {
        if (!this.employeeAlreadyExists(staffName)) {
            Employee newEmployee = new Employee(staffName, species);
            employees.add(newEmployee);
        }
    }

    private boolean employeeAlreadyExists(String staffName) {
        for (Employee employee : employees) {
            if (employee.getName().equals(staffName)) {
                return true;
            }
        }
        return false;
    }

    public ArrayList<Employee> getAllEmployees() {
        return employees;
    }

    public List<Employee> getAvailableEmployees() {
        return employees.stream()
                .filter(employee -> !employee.isExhausted())
                .collect(Collectors.toCollection(ArrayList::new));
    }

    public List<Employee> getExhaustedEmployees() {
        return employees.stream()
                .filter(Employee::isExhausted)
                .toList();
    }

    public Employee getAvailableEmployeeSuitableFor(Ambiance ambiance) {
        return getAvailableEmployees()
                .stream()
                .filter(e -> e.isSuitableAmbiance(ambiance))
                .findFirst()
                .orElse(null);
    }

    public void startNight() {
        employees.forEach(Employee::startNight);
    }

    public void endNight() {
        employees.forEach(Employee::endNight);
    }
}
