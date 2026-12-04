package ca.ulaval.glo4002.inn.domain.pantry.kitchen;

import java.util.List;

import ca.ulaval.glo4002.inn.domain.lastNightSummary.KitchenSummary;
import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.staff.Employee;

public class Kitchen {

    private final FoodType foodType;
    private final FoodReserve foodReserve;
    private FoodReserveShift foodReserveShift;

    public Kitchen(FoodType foodType, FoodReserve foodReserve, FoodReserveShift foodReserveShift) {
        this.foodType = foodType;
        this.foodReserve = foodReserve;
        this.foodReserveShift = foodReserveShift;
    }

    public Kitchen(FoodType foodType) {
        this.foodType = foodType;
        this.foodReserve = new FoodReserve(foodType);
        this.foodReserveShift = new FoodReserveShift();
    }

    public Kitchen copy() {
        return new Kitchen(foodType, foodReserve.copy(), foodReserveShift.copy());
    }

    public void discardExpiredIfNotFresh(int night) {
        if (!foodReserveShift.isFoodKeptFresh()) {
            foodReserve.discardExpiredFood(night, foodType);
        }
    }

    public int sendFoodToOccupant(int feedingQuantity) {
        int remainingNeeded = Math.min(feedingQuantity, foodReserveShift.getCookingCapacity());
        int totalReceived = foodReserve.takeFromShipments(remainingNeeded);

        foodReserveShift.consumeCapacity(totalReceived);

        return totalReceived;
    }

    public void startNewShift(int demand, List<Employee> cooks, String keeper) {
        foodReserveShift = new FoodReserveShift(demand, keeper);
        cooks.forEach(cook -> foodReserveShift.addCook(cook, foodType));
    }

    public KitchenSummary summarize() {
        return new KitchenSummary(
                foodType,
                foodReserveShift.getDemand(),
                foodReserveShift.getCooks(),
                foodReserveShift.getTotalCookingCapacity(),
                foodReserveShift.getFreshnessKeeper(),
                foodReserve.getStockedQuantity() + foodReserveShift.getServedQuantity());
    }

    public boolean hasExpiringAt(int night) {
        return foodReserve.hasExpiringAt(night, foodType);
    }

    public FoodType getFoodType() {
        return foodType;
    }

    public int getStockedQuantity() {
        return foodReserve.getStockedQuantity();
    }

    public int expiringQuantityAt(int night) {
        return foodReserve.expiringQuantityAt(night, foodType);
    }

    public FoodReserve getFoodReserve() {
        return foodReserve;
    }

    public FoodReserveShift getFoodReserveShift() {
        return foodReserveShift;
    }

    public void stock(int quantity, int night) {
        foodReserve.stock(quantity, night);
    }
}
