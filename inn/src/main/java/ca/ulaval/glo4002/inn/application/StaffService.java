package ca.ulaval.glo4002.inn.application;

import ca.ulaval.glo4002.inn.domain.Inn;
import ca.ulaval.glo4002.inn.domain.InnRepository;
import ca.ulaval.glo4002.inn.domain.rooms.actions.ConfigureRoomAction;
import ca.ulaval.glo4002.inn.domain.rooms.actions.ReconfigureRoomAction;
import ca.ulaval.glo4002.inn.domain.staff.Staff;
import ca.ulaval.glo4002.inn.domain.staff.actions.HireEmployeeAction;
import ca.ulaval.glo4002.inn.domain.travellers.actions.RequestStayAction;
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

    public Staff getStaff(){
        Inn inn = repository.getInn();
        return inn.getStaff();
    }
}
