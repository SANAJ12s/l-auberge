package ca.ulaval.glo4002.inn.domain.staff.dispatch;

import java.util.ArrayList;
import java.util.List;

import ca.ulaval.glo4002.inn.domain.rooms.Room;
import ca.ulaval.glo4002.inn.domain.rooms.Rooms;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Ambiance;
import ca.ulaval.glo4002.inn.domain.staff.Employee;
import ca.ulaval.glo4002.inn.domain.staff.HouseKeeper;
import ca.ulaval.glo4002.inn.domain.staff.Post;
import ca.ulaval.glo4002.inn.domain.travellers.Species;

public class HousekeepingDispatch implements Dispatch {

    private final Rooms rooms;
    private final List<HouseKeeper> houseKeepers = new ArrayList<>();

    public HousekeepingDispatch(Rooms rooms) {
        this.rooms = rooms;
    }

    @Override
    public void assign(List<Employee> available) {
        rooms.resetCleaning();
        for (Ambiance ambiance : rooms.occupiedAmbiancesByLowestRoomNumber()) {
            List<Room> occupiedRooms = rooms.occupiedRoomsWith(ambiance);
            Employee housekeeper = findHouseKeeper(available, ambiance);

            if (housekeeper != null) {
                housekeeper.assignPost(Post.HOUSEKEEPING, null);
                rooms.clean(ambiance);
                available.remove(housekeeper);
            }

            houseKeepers.add(new HouseKeeper(
                    //housekeeper. qqchose delegue a species
                    housekeeper.getSpecies().suitedTo(ambiance),
                    occupiedRooms.stream().map(Room::getRoomNumber).toList(),
                    occupiedRooms.stream().mapToInt(Room::countPresentOccupants).sum(),
                    housekeeper == null ? null : housekeeper.getName()));
        }
    }

    public List<HouseKeeper> getHouseKeepers() {
        return List.copyOf(houseKeepers);
    }

    private Employee findHouseKeeper(List<Employee> available, Ambiance ambiance) {
        return available.stream()
                .filter(employee -> employee.isSuitableAmbiance(ambiance))
                .findFirst()
                .orElse(null);
    }
}
