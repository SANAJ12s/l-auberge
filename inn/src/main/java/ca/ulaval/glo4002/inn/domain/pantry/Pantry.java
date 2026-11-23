package ca.ulaval.glo4002.inn.domain.pantry;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import ca.ulaval.glo4002.inn.domain.lastNightSummary.ReserveSummary;
import ca.ulaval.glo4002.inn.domain.staff.dispatch.KitchenAssignment;
import ca.ulaval.glo4002.inn.domain.staff.dispatch.KitchenSupply;
import ca.ulaval.glo4002.inn.domain.staff.dispatch.PantryStatus;
import ca.ulaval.glo4002.inn.domain.travellers.diet.PortionWidthdrawal;
import ca.ulaval.glo4002.inn.domain.travellers.diet.Servable;

public class Pantry implements Servable, KitchenSupply {

    private final List<ProcessedOrder> orders;
    private final List<Subscription> subscriptions;
    private final Map<FoodType, FoodReserve> foodReserves;

    private final FoodReserve plantFoodReserve = new FoodReserve(FoodType.PLANT);
    private final FoodReserve meatFoodReserve = new FoodReserve(FoodType.MEAT);
    private final FoodReserve mineralFoodReserve = new FoodReserve(FoodType.MINERAL);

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
                FoodType.PLANT, new FoodReserve(FoodType.PLANT),
                FoodType.MEAT, new FoodReserve(FoodType.MEAT),
                FoodType.MINERAL, new FoodReserve(FoodType.MINERAL)));
    }

    public void addOrder(ProcessedOrder processedOrder) {
        if (!processedOrder.isValid()) {
            return;
        }

        orders.add(processedOrder);
    }

    public void stockDeliveries(int night) {
        for (ProcessedOrder order : orders) {
            if (order.isDueAt(night)) {
                order.deliverTo(this, night);
            }
        }
        for (Subscription subscription : subscriptions) {
            if (subscription.isDueAt(night)) {
                subscription.deliverTo(this, night);
            }
        }
        orders.removeIf(order -> order.isDueAt(night));
    }

    public void stock(FoodType foodType, int quantity, int night) {
        foodReserves.get(foodType).stock(quantity, night);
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
        Subscription subscription = findActiveSubscription(subscriptionName);
        if (subscription != null) {
            subscription.cancel();
        }
    }

    public List<Subscription> getSubscriptions() {
        return subscriptions;
    }

    public void addSubscription(Subscription subscription) {
        if (!subscription.isValid()) {
            return;
        }

        if (hasActiveSubscription(subscription.getName())) {
            subscription.refuse(SubscriptionRefusal.SUBSCRIPTION_NAME_ALREADY_USED);
        }

        subscriptions.add(subscription);
    }

    public boolean hasActiveSubscription(String subscriptionName) {
        return findActiveSubscription(subscriptionName) != null;
    }

    private Subscription findActiveSubscription(String subscriptionName) {
        return subscriptions.stream()
                .filter(subscription -> subscription.isActive() && subscription.getName().equals(subscriptionName))
                .findFirst()
                .orElse(null);
    }

    public int sendFoodToOccupant(FoodType foodType, int quantity) {
        return foodReserves.get(foodType).sendFoodToOccupant(quantity);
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

    @Override
    public PantryStatus statusAt(int night) {
        Set<FoodType> expiringFoodTypes = foodReserves.values().stream()
                .filter(reserve -> reserve.hasExpiringAt(night))
                .map(FoodReserve::getFoodType)
                .collect(Collectors.toSet());
        return new PantryStatus(halfOrMoreExpires(night), expiringFoodTypes);
    }

    @Override
    public void prepareService(KitchenAssignment kitchenAssignment) {
        for (FoodReserve reserve : foodReserves.values()) {
            FoodType foodType = reserve.getFoodType();
            reserve.resetCooks();
            reserve.resetFreshness();
            reserve.setDemand(kitchenAssignment.demandFor(foodType));
            kitchenAssignment.cooksFor(foodType).forEach(reserve::addCook);

            String keeper = kitchenAssignment.freshnessKeeperFor(foodType);
            if (keeper != null) {
                reserve.keepFresh(keeper);
            }
        }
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

    public PortionWidthdrawal withdrawPlantPortions(int portions) {
        plantFoodReserve.withdraw(portions);
        return new PortionWidthdrawal(portions, FoodType.PLANT);
    }

    public PortionWidthdrawal withdrawMeatPortions(int portions) {
        meatFoodReserve.withdraw(portions);
        return new PortionWidthdrawal(portions, FoodType.MEAT);
    }

    public PortionWidthdrawal withdrawMineralPortions(int portions) {
        mineralFoodReserve.withdraw(portions);
        return new PortionWidthdrawal(portions, FoodType.MINERAL);
    }
}
