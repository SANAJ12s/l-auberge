package ca.ulaval.glo4002.inn.domain.pantry.kitchen;

import java.util.ArrayList;
import java.util.List;

import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.staff.Employee;

public class FoodReserveShift {

    private final List<String> cooks;

    private int demand;
    private int cookingCapacity;
    private int totalCookingCapacity;
    private String freshnessKeeper;

    public FoodReserveShift(
            int demand,
            List<String> cooks,
            int cookingCapacity,
            int totalCookingCapacity,
            String keeper) {
        this.cooks = new ArrayList<>(cooks);
        this.demand = demand;
        this.cookingCapacity = cookingCapacity;
        this.totalCookingCapacity = totalCookingCapacity;
        this.freshnessKeeper = keeper;
    }

    public FoodReserveShift(int demand, String keeper) {
        this.cooks = new ArrayList<>();
        this.demand = demand;
        this.freshnessKeeper = keeper;
    }

    public FoodReserveShift() {
        this.cooks = new ArrayList<>();
    }

    public FoodReserveShift copy() {
        return new FoodReserveShift(demand, cooks, cookingCapacity, totalCookingCapacity, freshnessKeeper);
    }

    public void addCook(Employee cook, FoodType foodType) {
        int yield = cook.cookingYield(foodType);

        cookingCapacity += yield;
        totalCookingCapacity += yield;

        cooks.add(cook.getName());
    }

    public void consumeCapacity(int quantity) {
        cookingCapacity -= quantity;
    }

    public int getDemand() {
        return demand;
    }

    public void setDemand(int demand) {
        this.demand = demand;
    }

    public List<String> getCooks() {
        return List.copyOf(cooks);
    }

    public int getCookingCapacity() {
        return cookingCapacity;
    }

    public int getTotalCookingCapacity() {
        return totalCookingCapacity;
    }

    public int getServedQuantity() {
        return totalCookingCapacity - cookingCapacity;
    }

    public void assignFreshnessKeeper(String employeeName) {
        freshnessKeeper = employeeName;
    }

    public boolean isFoodKeptFresh() {
        return freshnessKeeper != null;
    }

    public String getFreshnessKeeper() {
        return freshnessKeeper;
    }
}
