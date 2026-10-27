package ca.ulaval.glo4002.inn.domain.staff;

import ca.ulaval.glo4002.inn.domain.lastNightSummary.FreshnessPolicy;
import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.pantry.Pantry;
import ca.ulaval.glo4002.inn.domain.rooms.Room;
import ca.ulaval.glo4002.inn.domain.rooms.Rooms;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Ambiance;
import ca.ulaval.glo4002.inn.domain.travellers.Species;
import ca.ulaval.glo4002.inn.domain.travellers.Travellers;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class EmployeeDispatcher {
    private static final List<FoodType> RESERVE_ORDER = List.of(FoodType.MEAT, FoodType.PLANT, FoodType.MINERAL);

    public List<HouseKeeper> assignHousekeeping(List<Employee> available, Rooms rooms) {
        List<HouseKeeper> housekeeping = new ArrayList<>();
        rooms.resetCleaning();
        for (Ambiance ambiance : rooms.occupiedAmbiancesByLowestRoomNumber()) {
            List<Room> occupiedRooms = rooms.occupiedRoomsWith(ambiance);
            Employee housekeeper = available.stream()
                    .filter(e -> e.isSuitableAmbiance(ambiance))
                    .findFirst()
                    .orElse(null);
            if (housekeeper != null) {
                housekeeper.assignPost(Post.HOUSEKEEPING, null);
                rooms.clean(ambiance);
                available.remove(housekeeper);
            }
            housekeeping.add(new HouseKeeper(
                    Species.suitedTo(ambiance),
                    occupiedRooms.stream().map(Room::getRoomNumber).toList(),
                    occupiedRooms.stream().mapToInt(room -> room.getOccupants().size()).sum(),
                    housekeeper == null ? null : housekeeper.getName()));
        }
        return housekeeping;
    }

    public FreshnessPolicy assignKitchen(List<Employee> available, Pantry pantry, int currentNight , Travellers travellers) {
        if (pantry.halfOrMoreExpires(currentNight)) {
            assignFreshness(available, pantry, currentNight);
            assignCooks(available, travellers, pantry);
            return FreshnessPolicy.FRESHNESS_FIRST;
        }
        assignCooks(available, travellers, pantry);
        assignFreshness(available, pantry, currentNight);
        return FreshnessPolicy.SERVICE_FIRST;
    }

    private void assignFreshness(List<Employee> available, Pantry pantry, int currentNight) {
        pantry.resetFreshness();
        for (FoodType foodType : RESERVE_ORDER) {
            if(!pantry.hasExpiringReserveAt(foodType, currentNight)) {
                continue;
            }
            available.stream()
                    .filter(e -> e.produces(foodType))
                    .min(Comparator.comparingInt((Employee e) -> e.producedQuantity(foodType))
                            .thenComparing(Employee::getName))
                    .ifPresent(e -> {
                        e.assignPost(Post.FRESHNESS, foodType);
                        pantry.keepFresh(foodType, e.getName());
                        available.remove(e);
                    });
        }
    }



    private void assignCooks(List<Employee> available, Travellers travellers, Pantry pantry) {
        pantry.resetCooks();
        for (FoodType foodType : RESERVE_ORDER) {
            int demand = travellers.demandFor(foodType);
            pantry.setDemand(foodType, demand);
            int capacity = 0;
            while (capacity < demand) {
                Employee bestCook = bestCookFor(available, foodType);
                if (bestCook == null) {
                    break;
                }

                bestCook.assignPost(Post.KITCHEN, foodType);
                available.remove(bestCook);
                capacity += bestCook.producedQuantity(foodType);
                pantry.addCook(foodType, bestCook);
            }
        }
    }

    private  Employee bestCookFor (List<Employee> available, FoodType foodType) {
        return available.stream()
                .filter(employee -> employee.produces(foodType))
                .sorted(Comparator
                        .comparingInt((Employee employee) -> employee.producedQuantity(foodType))
                        .reversed()
                        .thenComparing(Employee::getName))
                .findFirst().orElse(null);


    }
}
