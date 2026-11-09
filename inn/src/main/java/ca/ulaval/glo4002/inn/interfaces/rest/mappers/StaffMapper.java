package ca.ulaval.glo4002.inn.interfaces.rest.mappers;

import java.util.List;

import ca.ulaval.glo4002.inn.domain.staff.Employee;
import ca.ulaval.glo4002.inn.domain.staff.Staff;
import ca.ulaval.glo4002.inn.domain.staff.actions.HireEmployeeAction;
import ca.ulaval.glo4002.inn.domain.travellers.Species;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.request.StaffRequest;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.StaffResponse;

public class StaffMapper {

    public HireEmployeeAction toAction(StaffRequest request) {
        return new HireEmployeeAction(
                request.staffName(),
                Species.fromString(request.species()));
    }

    public List<StaffResponse> toResponse(Staff staff) {
        return staff.getAllEmployees()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private StaffResponse toResponse(Employee employee) {
        return new StaffResponse(
                employee.getName(),
                employee.getSpecies().toString(),
                employee.getConsecutiveNights(),
                employee.isExhausted(),
                employee.getCurrentPost() != null
                        ? employee.getCurrentPost().toString()
                        : null,
                employee.getCurrentFoodType() != null
                        ? employee.getCurrentFoodType().toString()
                        : null);
    }
}
