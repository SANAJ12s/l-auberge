package ca.ulaval.glo4002.inn.domain.staff;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import ca.ulaval.glo4002.inn.domain.lastNightSummary.FreshnessPolicy;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.ShiftSummary;
import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.pantry.Pantry;
import ca.ulaval.glo4002.inn.domain.rooms.Room;
import ca.ulaval.glo4002.inn.domain.rooms.Rooms;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Ambiance;
import ca.ulaval.glo4002.inn.domain.travellers.Species;
import ca.ulaval.glo4002.inn.domain.travellers.Travellers;

public class EmployeeDispatcher {

    private static final List<FoodType> RESERVE_ORDER = List.of(FoodType.MEAT, FoodType.PLANT, FoodType.MINERAL);
    private List<Employee> availableStaff;

    public ShiftSummary establishShift(StaffingPolicy policy, Staff staff, Rooms rooms, Pantry pantry,
                                       Travellers travellers, int night) {
        staff.startNight();

        List<String> exhausted = namesOf(staff.getExhaustedEmployees());
        availableStaff = availableByName(staff);

        List<HouseKeeper> housekeeping = List.of();
        FreshnessPolicy freshnessPolicy = null;

        switch (policy) {
            case HOUSEKEEPING_FIRST -> {
                housekeeping = assignHousekeeping(rooms);
                freshnessPolicy = assignKitchen(pantry, night, travellers);
            }
            case KITCHEN_FIRST -> {
                freshnessPolicy = assignKitchen(pantry, night, travellers);
                housekeeping = assignHousekeeping(rooms);
            }
        }

        List<String> resting = namesOf(availableStaff);

        staff.endNight();

        StaffingPolicy staffingPolicy = policy == StaffingPolicy.INVALID ? null : policy;
        return new ShiftSummary(staffingPolicy, freshnessPolicy, housekeeping, List.of(), resting, exhausted);
    }

    private List<Employee> availableByName(Staff staff) {
        List<Employee> available = staff.getAvailableEmployees();
        available.sort(Comparator.comparing(Employee::getName));
        return available;
    }

    private List<String> namesOf(List<Employee> employees) {
        return employees.stream().map(Employee::getName).sorted().toList();
    }

    public List<HouseKeeper> assignHousekeeping(Rooms rooms) {
        List<HouseKeeper> housekeeping = new ArrayList<>();

        for (Ambiance ambiance : rooms.occupiedAmbiancesByLowestRoomNumber()) {
            List<Room> occupiedRooms = rooms.occupiedRoomsWith(ambiance);
            Employee housekeeper = availableStaff.stream()
                    .filter(e -> e.isSuitableAmbiance(ambiance))
                    .findFirst()
                    .orElse(null);
            if (housekeeper != null) {
                housekeeper.assignPost(Post.HOUSEKEEPING, null);
                rooms.clean(ambiance);
            }
            housekeeping.add(new HouseKeeper(
                    Species.suitedTo(ambiance),
                    occupiedRooms.stream().map(Room::getRoomNumber).toList(),
                    occupiedRooms.stream().mapToInt(Room::countPresentOccupants).sum(),
                    housekeeper == null ? null : housekeeper.getName()));
        }

        removeEmployedStaff(housekeeping.stream().map(HouseKeeper::staffName).toList());
        return housekeeping;
    }

    public FreshnessPolicy assignKitchen(Pantry pantry, int currentNight,
                                         Travellers travellers) {
        if (pantry.halfOrMoreExpires(currentNight)) {
            assignFreshness(pantry, currentNight);
            assignCooks(travellers, pantry);
            return FreshnessPolicy.FRESHNESS_FIRST;
        }
        assignCooks(travellers, pantry);
        assignFreshness(pantry, currentNight);
        return FreshnessPolicy.SERVICE_FIRST;
    }

    private void assignFreshness(Pantry pantry, int currentNight) {
        pantry.resetFreshness();
        List<String> staffNames = new ArrayList<>();

        for (FoodType foodType : RESERVE_ORDER) {
            if (!pantry.hasExpiringReserveAt(foodType, currentNight)) {
                continue;
            }
            availableStaff.stream()
                    .filter(e -> e.produces(foodType))
                    .min(Comparator.comparingInt((Employee e) -> e.cookingYield(foodType))
                            .thenComparing(Employee::getName))
                    .ifPresent(e -> {
                        e.assignPost(Post.FRESHNESS, foodType);
                        pantry.keepFresh(foodType, e.getName());
                        staffNames.add(e.getName());
                    });
        }
        removeEmployedStaff(staffNames);
    }

    private void assignCooks(Travellers travellers, Pantry pantry) {
        pantry.resetCooks();
        List<String> staffNames = new ArrayList<>();

        for (FoodType foodType : RESERVE_ORDER) {
            int demand = travellers.demandFor(foodType);
            pantry.setDemand(foodType, demand);

            int capacity = 0;
            while (capacity < demand) {
                Employee bestCook = bestCookFor(foodType);
                if (bestCook == null) {
                    break;
                }

                bestCook.assignPost(Post.KITCHEN, foodType);
                staffNames.add(bestCook.getName());

                capacity += bestCook.cookingYield(foodType);
                pantry.addCook(foodType, bestCook);
            }
        }

        removeEmployedStaff(staffNames);
    }

    private Employee bestCookFor(FoodType foodType) {
        return availableStaff.stream()
                .filter(employee -> employee.produces(foodType))
                .min(Comparator.comparingInt((Employee employee) -> employee.cookingYield(foodType))
                        .reversed()
                        .thenComparing(Employee::getName))
                .orElse(null);
    }

    private void removeEmployedStaff(List<String> staffNames) {
        List<Employee> employedStaff = availableStaff.stream()
                .filter(employee -> staffNames.contains(employee.getName()))
                .toList();

        availableStaff.removeAll(employedStaff);
    }
}
