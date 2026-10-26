package ca.ulaval.glo4002.inn.domain.pantry;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.IntStream;

public class FoodReserve {

    private final FoodType foodType;
    private final int maxCapacity;
    private final List<Shipment> shipments;
    private int stockedQuantity;
    private int totalDiscarded;
    private int totalOverflowed;

    public FoodReserve(
            FoodType foodType,
            int maxCapacity,
            List<Shipment> shipments,
            int stockedQuantity,
            int totalDiscarded,
            int totalOverflowed) {
        this.foodType = foodType;
        this.maxCapacity = maxCapacity;
        this.shipments = new ArrayList<>(shipments);
        this.stockedQuantity = stockedQuantity;
        this.totalDiscarded = totalDiscarded;
        this.totalOverflowed = totalOverflowed;
    }

    public FoodReserve(FoodType foodType, int maxCapacity) {
        this.foodType = foodType;
        this.maxCapacity = maxCapacity;
        this.shipments = new ArrayList<>();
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

    public int sendFoodToOccupant(int feedingQuantity) {
        List<Integer> indexesOrderedByExpiry = IntStream.range(0, shipments.size())
                .boxed()
                .sorted(Comparator.comparingInt(index -> shipments.get(index).getStockedAtNight()))
                .toList();

        int remainingNeeded = feedingQuantity;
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

        stockedQuantity -= totalReceived;
        return totalReceived;
    }
}
