package ca.ulaval.glo4002.inn.domain.staff.dispatch;

import java.util.ArrayList;
import java.util.List;

import ca.ulaval.glo4002.inn.domain.rooms.settings.Requirements;
import ca.ulaval.glo4002.inn.domain.staff.Employee;
import ca.ulaval.glo4002.inn.domain.staff.HouseKeeper;
import ca.ulaval.glo4002.inn.domain.staff.Post;

public class HousekeepingDispatch {

    private final HousekeepingSite houseKeepingSite;
    private final int night;
    private final HousekeepingAssignment housekeepingAssignment = new HousekeepingAssignment();
    private final List<HouseKeeper> houseKeepers = new ArrayList<>();

    public HousekeepingDispatch(HousekeepingSite rooms, int night) {
        this.houseKeepingSite = rooms;
        this.night = night;
    }

    public void assign(List<Employee> available) {
        HousekeepingStatus status = houseKeepingSite.statusAt(night);

        for (OccupiedAmbiance ambiance : status.occupiedAmbiances()) {
            Requirements requirements = ambiance.requirements();
            Employee housekeeper = findHouseKeeper(available, requirements);

            if (housekeeper != null) {
                housekeeper.assignPost(Post.HOUSEKEEPING, null);
                housekeepingAssignment.clean(requirements);
                available.remove(housekeeper);
            }

            houseKeepers.add(new HouseKeeper(
                    requirements,
                    ambiance.roomNumbers(),
                    ambiance.presentOccupants(),
                    housekeeper == null ? null : housekeeper.getName()));
        }

        houseKeepingSite.prepare(housekeepingAssignment);
    }

    public void reportTo(ShiftReport report) {
        report.recordHouseKeepers(houseKeepers);
    }

    private Employee findHouseKeeper(List<Employee> available, Requirements requirements) {
        return available.stream()
                .filter(employee -> employee.isSuitableAmbiance(requirements))
                .findFirst()
                .orElse(null);
    }
}
