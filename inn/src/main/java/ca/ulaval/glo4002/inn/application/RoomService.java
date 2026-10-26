package ca.ulaval.glo4002.inn.application;

import ca.ulaval.glo4002.inn.domain.Inn;
import ca.ulaval.glo4002.inn.domain.InnRepository;
import ca.ulaval.glo4002.inn.domain.InnRoomService;
import ca.ulaval.glo4002.inn.domain.rooms.actions.ConfigureRoomAction;
import ca.ulaval.glo4002.inn.domain.rooms.actions.ReconfigureRoomAction;
import ca.ulaval.glo4002.inn.domain.travellers.actions.RequestStayAction;
import jakarta.inject.Inject;

public class RoomService implements InnRoomService {

    private final InnRepository repository;

    @Inject
    public RoomService(InnRepository repository) {
        this.repository = repository;
    }

    @Override
    public void setUpRoom(ConfigureRoomAction room) {
        Inn inn = repository.getInn();
        inn.getFrontDesk().addRoomAction(room);
        repository.save(inn);
    }

    @Override
    public void reconfigureRoom(ReconfigureRoomAction room) {
        Inn inn = repository.getInn();
        inn.getFrontDesk().addRoomAction(room);
        repository.save(inn);
    }

    @Override
    public void bookAStay(RequestStayAction stay) {
        Inn inn = repository.getInn();
        inn.getFrontDesk().addRoomAction(stay);
        repository.save(inn);
    }
}
