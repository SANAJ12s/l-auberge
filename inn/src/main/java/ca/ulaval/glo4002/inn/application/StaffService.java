package ca.ulaval.glo4002.inn.application;

import ca.ulaval.glo4002.inn.domain.Inn;
import ca.ulaval.glo4002.inn.domain.InnRepository;
import ca.ulaval.glo4002.inn.domain.staff.StaffMembers;
import ca.ulaval.glo4002.inn.domain.staff.actions.HireEmployeeAction;
import jakarta.inject.Inject;

public class StaffService {

    private final InnRepository repository;

    @Inject
    public StaffService(InnRepository repository) {
        this.repository = repository;
    }

    public void hire(HireEmployeeAction employee) {
        Inn inn = repository.getInn();
        inn.addEmployeeAction(employee);
        repository.save(inn);
    }

    public StaffMembers getStaffMembers() {
        Inn inn = repository.getInn();
        return inn.getStaffMembers();
    }
}
