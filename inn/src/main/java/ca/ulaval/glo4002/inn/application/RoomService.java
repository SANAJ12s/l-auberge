package ca.ulaval.glo4002.inn.application;

import ca.ulaval.glo4002.inn.domain.Inn;
import ca.ulaval.glo4002.inn.domain.InnRepository;
import ca.ulaval.glo4002.inn.domain.InnRoomService;
import ca.ulaval.glo4002.inn.domain.rooms.actions.ConfigureRoomAction;
import ca.ulaval.glo4002.inn.domain.rooms.actions.ReconfigureRoomAction;
import ca.ulaval.glo4002.inn.domain.travellers.actions.RequestStayAction;

public class RoomService implements InnRoomService {

    private final InnRepository repository;
    private final Inn inn;

    public RoomService(InnRepository repository) {
        this.repository = repository;
        inn = repository.getInn();
    }

    public void setUpRoom(ConfigureRoomAction room) {
        inn.getFrontDesk().addRoomAction(room);
        repository.save(inn);
    }

    public void reconfigureRoom(ReconfigureRoomAction room) {
        inn.getFrontDesk().addRoomAction(room);
        repository.save(inn);
    }

    public void bookAStay(RequestStayAction stay) {
        inn.getFrontDesk().addRoomAction(stay);
        repository.save(inn);
    }
}
