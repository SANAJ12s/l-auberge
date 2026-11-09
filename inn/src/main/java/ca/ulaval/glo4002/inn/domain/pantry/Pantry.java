package ca.ulaval.glo4002.inn.domain.pantry;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import ca.ulaval.glo4002.inn.domain.lastNightSummary.ReserveSummary;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.Serving;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.Servings;
import ca.ulaval.glo4002.inn.domain.staff.Employee;

public class Pantry {

    private static final int PLANT_MAX_CAPACITY = 40;
    private static final int MEAT_MAX_CAPACITY = 30;
    private static final int MINERAL_MAX_CAPACITY = 100;

    private final List<ProcessedOrder> orders;
    private final List<Subscription> subscriptions;
    private final Map<FoodType, FoodReserve> foodReserves;
    private final Servings servings = new Servings();

    public Pantry(Map<FoodType, FoodReserve> foodReserves, List<ProcessedOrder> orders,
            List<Subscription> subscriptions) {
        this.orders = new ArrayList<>(orders);
        this.subscriptions = new ArrayList<>(subscriptions);
        this.foodReserves = new EnumMap<>(foodReserves);
    }

    public Pantry() {
        this.orders = new ArrayList<>();
        this.subscriptions = new ArrayList<>();
        this.foodReserves = new EnumMap<>(Map.of(
                FoodType.PLANT, new FoodReserve(FoodType.PLANT, PLANT_MAX_CAPACITY),
                FoodType.MEAT, new FoodReserve(FoodType.MEAT, MEAT_MAX_CAPACITY),
                FoodType.MINERAL, new FoodReserve(FoodType.MINERAL, MINERAL_MAX_CAPACITY)));
    }

    public void addOrder(ProcessedOrder processedOrder) {
        if (processedOrder.foodType() == FoodType.INVALID || processedOrder.quantity() <= 0
                || processedOrder.deliveryNight() - processedOrder.orderedAtNight() < 0) {
            return;
        }

        orders.add(processedOrder);
    }

    public void stockDeliveries(int night) {
        for (ProcessedOrder order : orders) {
            if (order.deliveryNight() == night) {
                foodReserves.get(order.foodType()).stock(order.quantity(), night);
            }
        }
        for (Subscription subscription : subscriptions) {
            if (subscription.isDueAt(night)) {
                foodReserves.get(subscription.getFoodType()).stock(subscription.getQuantity(), night);
                subscription.processDelivery();
            }
        }
        orders.removeIf(order -> order.deliveryNight() == night);
    }

    public void discardExpired(int night) {
        for (FoodReserve reserve : foodReserves.values()) {
            reserve.discardExpired(night);
        }
    }

    public List<ProcessedOrder> getOrders() {
        return orders.stream()
                .sorted(Comparator.comparingInt(ProcessedOrder::deliveryNight))
                .toList();
    }

    public Map<FoodType, FoodReserve> getFoodReserves() {
        return Collections.unmodifiableMap(foodReserves);
    }

    public void cancelSubscription(String subscriptionName) {
        for (Subscription subscription : subscriptions) {
            if (subscription.isActive() && subscription.getName().equals(subscriptionName)) {
                subscription.cancel();
                return;
            }
        }
    }

    public List<Subscription> getSubscriptions() {
        return subscriptions;
    }

    public void addSubscription(Subscription subscription) {
        if (subscription.getFoodType() == FoodType.INVALID || subscription.getQuantity() <= 0
                || subscription.getPeriod() <= 0) {
            return;
        }

        if (hasActiveSubscription(subscription.getName())) {
            subscription.refuse(Subscription.NAME_ALREADY_USED);
        }

        subscriptions.add(subscription);
    }

    public boolean hasActiveSubscription(String subscriptionName) {
        for (Subscription subscription : subscriptions) {
            if (subscription.isActive() && subscription.getName().equals(subscriptionName)) {
                return true;
            }
        }
        return false;
    }

    public int sendFoodToOccupant(FoodType foodType, int quantity) {
        return foodReserves.get(foodType).sendFoodToOccupant(quantity);
    }

    public void addServings(Serving serving) {
        servings.addServing(serving);
    }

    public void clearServings() {
        servings.clearServings();
    }

    public void addServingSnapshot(Servings servingsSnapshot) {
        if (servings != null) {
            servingsSnapshot.addAllFrom(servings);
        }
    }

    public boolean halfOrMoreExpires(int night) {
        int totalStock = 0;
        int totalExpiring = 0;
        for (FoodReserve reserve : foodReserves.values()) {
            totalStock += reserve.getStockedQuantity();
            totalExpiring += reserve.expiringQuantityAt(night);
        }
        if (totalStock == 0) {
            return false;
        }
        return totalExpiring * 2 >= totalStock;
    }

    public boolean hasExpiringReserveAt(FoodType foodType, int currentNight) {
        FoodReserve reserve = foodReserves.get(foodType);
        return reserve.hasExpiringAt(currentNight);
    }

    public void resetCooks() {
        foodReserves.values().forEach(FoodReserve::resetCooks);
    }

    public void addCook(FoodType foodType, Employee bestCook) {
        foodReserves.get(foodType).addCook(bestCook);
    }

    public void resetFreshness() {
        foodReserves.values().forEach(FoodReserve::resetFreshness);
    }

    public void keepFresh(FoodType foodType, String employeeName) {
        foodReserves.get(foodType).keepFresh(employeeName);
    }

    public void setDemand(FoodType foodType, int demand) {
        foodReserves.get(foodType).setDemand(demand);
    }

    public void recordStockAtServiceTime() {
        foodReserves.values().forEach(FoodReserve::recordStockAtServiceTime);
    }

    public List<ReserveSummary> summarizeReserves() {
        return foodReserves.values()
                .stream()
                .map(FoodReserve::summarize)
                .toList();
    }
}
