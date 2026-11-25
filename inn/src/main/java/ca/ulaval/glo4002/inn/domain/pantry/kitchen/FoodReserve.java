package ca.ulaval.glo4002.inn.domain.pantry.kitchen;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.pantry.Shipment;

public class FoodReserve {

    private final int maxFoodCapacity;
    private final List<Shipment> shipments;

    private int stockedQuantity;
    private int totalDiscarded;
    private int totalOverflowed;
    private int stockAtServiceTime;

    public FoodReserve(
            int maxCapacity,
            List<Shipment> shipments,
            int stockedQuantity,
            int totalDiscarded,
            int totalOverflowed,
            int stockAtServiceTime) {
        this.maxFoodCapacity = maxCapacity;
        this.shipments = new ArrayList<>(shipments);
        this.stockedQuantity = stockedQuantity;
        this.totalDiscarded = totalDiscarded;
        this.totalOverflowed = totalOverflowed;
        this.stockAtServiceTime = stockAtServiceTime;
    }

    public FoodReserve(FoodType foodType) {
        this.maxFoodCapacity = foodType.getMaxStockingCapacity();
        this.shipments = new ArrayList<>();
        this.stockedQuantity = 0;
        this.totalDiscarded = 0;
        this.totalOverflowed = 0;
    }

    // pourrait retourner sommaire
    public void stock(int quantity, int night) {
        int quantityThatFits = Math.min(quantity, availableSpace());
        if (quantityThatFits > 0) {
            shipments.add(new Shipment(quantityThatFits, night));
            stockedQuantity += quantityThatFits;
        }
        totalOverflowed += quantity - quantityThatFits;
    }

    public void discardExpiredFood(int night, FoodType foodType) {
        for (Shipment shipment : shipments) {
            int discardedQuantity = shipment.discardIfExpiredAt(night, foodType);

            totalDiscarded += discardedQuantity;
            stockedQuantity -= discardedQuantity;
        }
    }

    public int takeFromShipments(int totalRequested) {
        int remaining = totalRequested;
        int totalReceived = 0;

        for (Shipment shipment : shipmentsByStockingNight()) {
            if (remaining == 0) {
                break;
            }

            int takenQuantity = shipment.take(remaining);
            remaining -= takenQuantity;
            totalReceived += takenQuantity;
        }

        stockedQuantity -= totalReceived;
        return totalReceived;
    }

    private List<Shipment> shipmentsByStockingNight() {
        return shipments.stream()
                .sorted(Comparator.comparingInt(Shipment::getStockedAtNight))
                .toList();
    }

    public int expiringQuantityAt(int night, FoodType foodType) {
        return shipments.stream()
                .mapToInt(shipment -> shipment.expiringQuantityAt(night, foodType))
                .sum();
    }

    private int availableSpace() {
        return maxFoodCapacity - stockedQuantity;
    }

    public boolean hasExpiringAt(int night, FoodType foodType) {
        return expiringQuantityAt(night, foodType) > 0;
    }

    public int getMaxFoodCapacity() {
        return maxFoodCapacity;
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

    public int getStockAtServiceTime() {
        return stockAtServiceTime;
    }

    public void recordStockAtServiceTime() {
        this.stockAtServiceTime = stockedQuantity;
    }
}
