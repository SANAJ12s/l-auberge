package ca.ulaval.glo4002.inn.domain.pantry.kitchen;

import ca.ulaval.glo4002.inn.domain.lastNightSummary.KitchenSummary;
import ca.ulaval.glo4002.inn.domain.pantry.FoodType;

import java.util.List;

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

    public void startNewShift(int demand, List<String> cooks, String keeper) {
        foodReserveShift = new FoodReserveShift(demand, cooks, keeper);
    }

    public KitchenSummary summarize() {
        return new KitchenSummary(
                foodType,
                foodReserveShift.getDemand(),
                foodReserveShift.getCooks(),
                foodReserve.getMaxFoodCapacity(),
                foodReserveShift.getFreshnessKeeper(),
                foodReserve.getStockAtServiceTime()
        );
    }

    public void recordStockAtServiceTime() {
        foodReserve.recordStockAtServiceTime();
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
