package ca.ulaval.glo4002.inn.domain.staff;

import ca.ulaval.glo4002.inn.domain.travellers.Species;

import java.util.ArrayList;

public class Staff extends ArrayList<Employee> {
    public void addEmployee(String staffName, Species species){
        if (!this.employeeAlreadyExists(staffName)){
            Employee newEmployee = new Employee(staffName, species);
            this.add(newEmployee);
        }
    }

    private boolean employeeAlreadyExists(String staffName){
        for (Employee employee: this){
            if (employee.getName() == staffName){
                return true;
            }
        }
        return false;
    }
}
