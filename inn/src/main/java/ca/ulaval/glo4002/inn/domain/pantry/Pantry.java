package ca.ulaval.glo4002.inn.domain.pantry;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Pantry {

    private static final int PLANT_MAX_CAPACITY = 40;
    private static final int MEAT_MAX_CAPACITY = 30;
    private static final int MINERAL_MAX_CAPACITY = 100;

    private List<ProcessedOrder> orders;
    private List<FoodReserve> foodReserves;

    public Pantry() {
        this.orders = new ArrayList<>();
        this.foodReserves = List.of(
                new FoodReserve(FoodType.PLANT, PLANT_MAX_CAPACITY),
                new FoodReserve(FoodType.MEAT, MEAT_MAX_CAPACITY),
                new FoodReserve(FoodType.MINERAL, MINERAL_MAX_CAPACITY));
    }

    public void addOrder(ProcessedOrder order) {
        this.orders.add(order);
    }

    public void processNight(int night) {
        stockDeliveries(night);
        discardExpired(night);
    }

    private void stockDeliveries(int night) {
        for (ProcessedOrder order : orders) {
            if (order.deliveryNight() == night) {
                reserveFor(order.foodType()).stock(order.quantity(), night);
            }
        }
        orders.removeIf(order -> order.deliveryNight() == night);
    }

    private void discardExpired(int night) {
        for (FoodReserve reserve : foodReserves) {
            reserve.discardExpired(night);
        }
    }

    private FoodReserve reserveFor(FoodType foodType) {
        return foodReserves.stream()
                .filter(reserve -> reserve.getFoodType() == foodType)
                .findFirst()
                .orElseThrow();
    }

    public List<ProcessedOrder> getOrders() {
        return orders.stream()
                .sorted(Comparator.comparingInt(ProcessedOrder::deliveryNight))
                .toList();
    }

    public List<FoodReserve> getFoodReserves() {
        return foodReserves;
    }
}
