package ca.ulaval.glo4002.inn.domain.rooms.rejections;
import ca.ulaval.glo4002.inn.domain.rooms.Room;
import java.util.ArrayList;


public class RejectedRooms extends ArrayList<Room> {
    public void reject(Room room) {
        this.add(room);
    }
}
