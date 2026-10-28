package ca.ulaval.glo4002.inn.domain.staff;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import ca.ulaval.glo4002.inn.domain.travellers.Species;

public class Staff extends ArrayList<Employee> {

    public void addEmployee(String staffName, Species species) {
        if (!this.employeeAlreadyExists(staffName)) {
            Employee newEmployee = new Employee(staffName, species);
            this.add(newEmployee);
        }
    }

    private boolean employeeAlreadyExists(String staffName) {
        for (Employee employee : this) {
            if (employee.getName().equals(staffName)) {
                return true;
            }
        }
        return false;
    }

    public List<Employee> getAvailableEmployees() {
        return this.stream()
                .filter(e -> !e.isExhausted())
                .collect(Collectors.toCollection(ArrayList::new));
    }
}
