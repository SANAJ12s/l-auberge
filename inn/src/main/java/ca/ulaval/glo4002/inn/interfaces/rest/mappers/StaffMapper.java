package ca.ulaval.glo4002.inn.interfaces.rest.mappers;

import java.util.List;

import ca.ulaval.glo4002.inn.domain.species.SpeciesFactory;
import ca.ulaval.glo4002.inn.domain.staff.Employee;
import ca.ulaval.glo4002.inn.domain.staff.StaffMembers;
import ca.ulaval.glo4002.inn.domain.staff.actions.HireEmployeeAction;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.request.StaffRequest;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.StaffResponse;
import jakarta.inject.Inject;

public class StaffMapper {

    private final SpeciesFactory speciesFactory;

    @Inject
    public StaffMapper(SpeciesFactory speciesFactory) {
        this.speciesFactory = speciesFactory;
    }

    public HireEmployeeAction toAction(StaffRequest request) {
        return new HireEmployeeAction(
                request.staffName(),
                speciesFactory.createStaffSpecies(request.species()));
    }

    public List<StaffResponse> toResponse(StaffMembers staffMembers) {
        return staffMembers.getEmployees()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private StaffResponse toResponse(Employee employee) {
        return new StaffResponse(
                employee.getName(),
                employee.getSpeciesType().name(),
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
