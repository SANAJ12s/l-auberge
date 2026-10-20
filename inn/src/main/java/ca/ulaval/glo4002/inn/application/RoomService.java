package ca.ulaval.glo4002.inn.application;

import ca.ulaval.glo4002.inn.domain.InnRepository;
import ca.ulaval.glo4002.inn.domain.InnRoomService;
import ca.ulaval.glo4002.inn.domain.FrontDesk;
import ca.ulaval.glo4002.inn.domain.rooms.actions.ConfigureRoomAction;
import ca.ulaval.glo4002.inn.domain.rooms.actions.ReconfigureRoomAction;
import ca.ulaval.glo4002.inn.domain.travellers.actions.RequestStayAction;

public class RoomService implements InnRoomService {

    private final FrontDesk frontDesk;

    public RoomService(InnRepository repository) {
        frontDesk = repository.getInn().getFrontDesk();
    }

    public void setUpRoom(ConfigureRoomAction room) {
        frontDesk.addRoomAction(room);
    }

    public void reconfigureRoom(ReconfigureRoomAction room) {
        frontDesk.addRoomAction(room);
    }

    public void bookAStay(RequestStayAction stay) {
        frontDesk.addRoomAction(stay);
    }
}
