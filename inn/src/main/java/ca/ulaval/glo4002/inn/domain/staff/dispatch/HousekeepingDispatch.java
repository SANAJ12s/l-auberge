package ca.ulaval.glo4002.inn.domain.staff.dispatch;

import java.util.ArrayList;
import java.util.List;

import ca.ulaval.glo4002.inn.domain.rooms.Room;
import ca.ulaval.glo4002.inn.domain.rooms.Rooms;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Requirements;
import ca.ulaval.glo4002.inn.domain.staff.Employee;
import ca.ulaval.glo4002.inn.domain.staff.HouseKeeper;
import ca.ulaval.glo4002.inn.domain.staff.Post;

public class HousekeepingDispatch implements Dispatch {

    private final Rooms rooms;
    private final List<HouseKeeper> houseKeepers = new ArrayList<>();

    public HousekeepingDispatch(Rooms rooms) {
        this.rooms = rooms;
    }

    @Override
    public void assign(List<Employee> available) {
        rooms.resetCleaning();
        for (Requirements requirements : rooms.occupiedAmbiancesByLowestRoomNumber()) {
            List<Room> occupiedRooms = rooms.occupiedRoomsWith(requirements);
            Employee housekeeper = findHouseKeeper(available, requirements);

            if (housekeeper != null) {
                housekeeper.assignPost(Post.HOUSEKEEPING, null);
                rooms.clean(requirements);
                available.remove(housekeeper);
            }

            houseKeepers.add(new HouseKeeper(
                    // housekeeper. qqchose delegue a species
                    housekeeper.getSpecies().suitedTo(requirements),
                    occupiedRooms.stream().map(Room::getRoomNumber).toList(),
                    occupiedRooms.stream().mapToInt(Room::countPresentOccupants).sum(),
                    housekeeper == null ? null : housekeeper.getName()));
        }
    }

    public List<HouseKeeper> getHouseKeepers() {
        return List.copyOf(houseKeepers);
    }

    private Employee findHouseKeeper(List<Employee> available, Requirements requirements) {
        return available.stream()
                .filter(employee -> employee.isSuitableAmbiance(requirements))
                .findFirst()
                .orElse(null);
    }
}
