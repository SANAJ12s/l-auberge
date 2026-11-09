package ca.ulaval.glo4002.inn.domain.pantry;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.IntStream;

import ca.ulaval.glo4002.inn.domain.lastNightSummary.ReserveSummary;
import ca.ulaval.glo4002.inn.domain.staff.Employee;

public class FoodReserve {

    private final FoodType foodType;
    private final int maxCapacity;
    private final List<Shipment> shipments;
    private final List<String> cooks;
    private int stockedQuantity;
    private int totalDiscarded;
    private int totalOverflowed;
    private int cookingCapacity;
    private int totalCookingCapacity;
    private int demand;
    private int stockAtServiceTime;
    private String freshnessKeeper;

    public FoodReserve(
            FoodType foodType,
            int maxCapacity,
            List<Shipment> shipments,
            int stockedQuantity,
            int totalDiscarded,
            int totalOverflowed,
            int cookingCapacity,
            int totalCookingCapacity,
            int demand,
            int stockAtServiceTime,
            List<String> cooks,
            String freshnessKeeper) {
        this.foodType = foodType;
        this.maxCapacity = maxCapacity;
        this.shipments = new ArrayList<>(shipments);
        this.stockedQuantity = stockedQuantity;
        this.totalDiscarded = totalDiscarded;
        this.totalOverflowed = totalOverflowed;
        this.cookingCapacity = cookingCapacity;
        this.totalCookingCapacity = totalCookingCapacity;
        this.demand = demand;
        this.stockAtServiceTime = stockAtServiceTime;
        this.cooks = new ArrayList<>(cooks);
        this.freshnessKeeper = freshnessKeeper;
    }

    public FoodReserve(FoodType foodType, int maxCapacity) {
        this.foodType = foodType;
        this.maxCapacity = maxCapacity;
        this.shipments = new ArrayList<>();
        this.cooks = new ArrayList<>();
        this.stockedQuantity = 0;
        this.totalDiscarded = 0;
        this.totalOverflowed = 0;
    }

    public void stock(int quantity, int night) {
        int quantityThatFits = Math.min(quantity, availableSpace());
        if (quantityThatFits > 0) {
            shipments.add(new Shipment(quantityThatFits, night));
            stockedQuantity += quantityThatFits;
        }
        totalOverflowed += quantity - quantityThatFits;
    }

    public void discardExpired(int night) {
        if (isKeptFresh()) {
            return;
        }
        for (Shipment shipment : shipments) {
            if (shipment.isExpiredAt(night, foodType)) {
                int remainingQuantity = shipment.getQuantity();
                shipment.discard(night);
                totalDiscarded += remainingQuantity;
                stockedQuantity -= remainingQuantity;
            }
        }
    }

    private int availableSpace() {
        return maxCapacity - stockedQuantity;
    }

    public FoodType getFoodType() {
        return foodType;
    }

    public int getMaxCapacity() {
        return maxCapacity;
    }

    public int getStockedQuantity() {
        return stockedQuantity;
    }

    public List<Shipment> getShipments() {
        return List.copyOf(shipments);
    }

    public int getTotalDiscarded() {
        return totalDiscarded;
    }

    public int getTotalOverflowed() {
        return totalOverflowed;
    }

    public int getCookingCapacity() {
        return cookingCapacity;
    }

    public int getTotalCookingCapacity() {
        return totalCookingCapacity;
    }

    public int getDemand() {
        return demand;
    }

    public int getStockAtServiceTime() {
        return stockAtServiceTime;
    }

    public List<String> getCooks() {
        return List.copyOf(cooks);
    }

    public String getFreshnessKeeper() {
        return freshnessKeeper;
    }

    public int sendFoodToOccupant(int feedingQuantity) {
        List<Integer> indexesOrderedByExpiry = IntStream.range(0, shipments.size())
                .boxed()
                .sorted(Comparator.comparingInt(index -> shipments.get(index).getStockedAtNight()))
                .toList();

        int servableAmount = getAvailableFood(indexesOrderedByExpiry, Math.min(feedingQuantity, cookingCapacity));

        stockedQuantity -= servableAmount;
        cookingCapacity -= servableAmount;
        return servableAmount;
    }

    private int getAvailableFood(List<Integer> indexesOrderedByExpiry, int requestedQuantity) {
        int remainingNeeded = requestedQuantity;
        int totalReceived = 0;
        for (int index : indexesOrderedByExpiry) {
            if (remainingNeeded <= 0) {
                break;
            }
            Shipment shipment = shipments.get(index);
            if (!shipment.isInStock()) {
                continue;
            }
            int consumedQuantity = Math.min(shipment.getQuantity(), remainingNeeded);
            if (consumedQuantity <= 0) {
                continue;
            }
            shipments.set(index, new Shipment(shipment.getQuantity() - consumedQuantity, shipment.getStockedAtNight()));
            remainingNeeded -= consumedQuantity;
            totalReceived += consumedQuantity;
        }
        return totalReceived;
    }

    public int expiringQuantityAt(int night) {
        return shipments.stream()
                .filter(shipment -> shipment.isExpiredAt(night, foodType))
                .mapToInt(Shipment::getQuantity)
                .sum();
    }

    public boolean hasExpiringAt(int night) {
        return expiringQuantityAt(night) > 0;
    }

    public void resetCooks() {
        cookingCapacity = 0;
        totalCookingCapacity = 0;
        demand = 0;
        cooks.clear();
    }

    public void addCook(Employee bestCook) {
        cookingCapacity += bestCook.cookingYield(foodType);
        totalCookingCapacity += bestCook.cookingYield(foodType);
        cooks.add(bestCook.getName());
    }

    public void setDemand(int demand) {
        this.demand = demand;
    }

    public void recordStockAtServiceTime() {
        stockAtServiceTime = stockedQuantity;
    }

    public ReserveSummary summarize() {
        return new ReserveSummary(foodType, demand, List.copyOf(cooks), totalCookingCapacity,
                freshnessKeeper, stockAtServiceTime);
    }

    public void keepFresh(String employeeName) {
        this.freshnessKeeper = employeeName;
    }

    public void resetFreshness() {
        this.freshnessKeeper = null;
    }

    public boolean isKeptFresh() {
        return freshnessKeeper != null;
    }
}
