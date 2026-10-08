package ca.ulaval.glo4002.inn.domain.pantry;

import java.util.ArrayList;
import java.util.List;

public class FoodReserve {

    private final FoodType foodType;
    private final int maxCapacity;
    private final List<Shipment> shipments;
    private int stockedQuantity;
    private int totalDiscarded;
    private int totalOverflowed;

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
                shipment.discard(night);
                totalDiscarded += shipment.getQuantity();
                stockedQuantity -= shipment.getQuantity();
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
}
