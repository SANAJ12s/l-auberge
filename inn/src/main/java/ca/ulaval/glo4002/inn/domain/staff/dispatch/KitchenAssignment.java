package ca.ulaval.glo4002.inn.domain.staff.dispatch;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.staff.Employee;

public class KitchenAssignment {

    private final Map<FoodType, List<Employee>> cooks = new EnumMap<>(FoodType.class);
    private final Map<FoodType, Integer> demands = new EnumMap<>(FoodType.class);
    private final Map<FoodType, String> freshnessKeepers = new EnumMap<>(FoodType.class);

    public void addCook(FoodType foodType, Employee cook) {
        cooks.computeIfAbsent(foodType, type -> new ArrayList<>()).add(cook);
    }

    public void setDemand(FoodType foodType, int demand) {
        demands.put(foodType, demand);
    }

    public void keepFresh(FoodType foodType, String employeeName) {
        freshnessKeepers.put(foodType, employeeName);
    }

    public List<Employee> cooksFor(FoodType foodType) {
        return List.copyOf(cooks.getOrDefault(foodType, List.of()));
    }

    public int demandFor(FoodType foodType) {
        return demands.getOrDefault(foodType, 0);
    }

    public String freshnessKeeperFor(FoodType foodType) {
        return freshnessKeepers.get(foodType);
    }
}
