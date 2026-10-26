package ca.ulaval.glo4002.inn.domain;

import ca.ulaval.glo4002.inn.domain.rooms.actions.ConfigureRoomAction;
import ca.ulaval.glo4002.inn.domain.rooms.actions.ReconfigureRoomAction;
import ca.ulaval.glo4002.inn.domain.travellers.actions.RequestStayAction;

public interface InnRoomService {

    void setUpRoom(ConfigureRoomAction room);

    void reconfigureRoom(ReconfigureRoomAction room);

    void bookAStay(RequestStayAction stay);
}
