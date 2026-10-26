package ca.ulaval.glo4002.inn.application;

import ca.ulaval.glo4002.inn.domain.Inn;
import ca.ulaval.glo4002.inn.domain.InnRepository;
import ca.ulaval.glo4002.inn.domain.rooms.actions.ConfigureRoomAction;
import ca.ulaval.glo4002.inn.domain.rooms.actions.ReconfigureRoomAction;
import ca.ulaval.glo4002.inn.domain.travellers.actions.RequestStayAction;
import jakarta.inject.Inject;

public class RoomService {

    private final InnRepository repository;

    @Inject
    public RoomService(InnRepository repository) {
        this.repository = repository;
    }

    public void setUpRoom(ConfigureRoomAction room) {
        Inn inn = repository.getInn();
        inn.getFrontDesk().addRoomAction(room);
        repository.save(inn);
    }

    public void reconfigureRoom(ReconfigureRoomAction room) {
        Inn inn = repository.getInn();
        inn.getFrontDesk().addRoomAction(room);
        repository.save(inn);
    }

    public void bookAStay(RequestStayAction stay) {
        Inn inn = repository.getInn();
        inn.getFrontDesk().addRoomAction(stay);
        repository.save(inn);
    }
}
