package ca.ulaval.glo4002.inn.domain.pantry;

import java.util.*;
import java.util.stream.Collectors;

import ca.ulaval.glo4002.inn.domain.lastNightSummary.KitchenSummary;
import ca.ulaval.glo4002.inn.domain.pantry.kitchen.FoodReserve;
import ca.ulaval.glo4002.inn.domain.pantry.kitchen.Kitchen;
import ca.ulaval.glo4002.inn.domain.staff.Employee;
import ca.ulaval.glo4002.inn.domain.staff.dispatch.KitchenAssignment;
import ca.ulaval.glo4002.inn.domain.staff.dispatch.KitchenSupply;
import ca.ulaval.glo4002.inn.domain.staff.dispatch.PantryStatus;

public class Pantry implements KitchenSupply {

    private final List<ProcessedOrder> orders;
    private final List<Subscription> subscriptions;
    private final Map<FoodType, Kitchen> kitchens;

    public Pantry(List<ProcessedOrder> orders,
            List<Subscription> subscriptions,
            Map<FoodType, Kitchen> kitchens) {
        this.orders = new ArrayList<>(orders);
        this.subscriptions = new ArrayList<>(subscriptions);
        this.kitchens = new EnumMap<>(kitchens);
    }

    public Pantry() {
        this.orders = new ArrayList<>();
        this.subscriptions = new ArrayList<>();
        this.kitchens = new EnumMap<>(Map.of(
                FoodType.PLANT, new Kitchen(FoodType.PLANT),
                FoodType.MEAT, new Kitchen(FoodType.MEAT),
                FoodType.MINERAL, new Kitchen(FoodType.MINERAL)));
    }

    public Pantry copy() {
        Map<FoodType, Kitchen> kitchenCopies = new EnumMap<>(FoodType.class);
        kitchens.forEach((foodType, kitchen) -> kitchenCopies.put(foodType, kitchen.copy()));
        return new Pantry(orders, subscriptions.stream().map(Subscription::copy).toList(), kitchenCopies);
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
        kitchens.get(foodType).stock(quantity, night);
    }

    public void discardExpired(int night) {
        for (Kitchen kitchen : kitchens.values()) {
            kitchen.discardExpiredIfNotFresh(night);
        }
    }

    public List<ProcessedOrder> getOrders() {
        return orders.stream()
                .sorted(Comparator.comparingInt(ProcessedOrder::deliveryNight))
                .toList();
    }

    public Map<FoodType, FoodReserve> getFoodReserves() {
        Map<FoodType, FoodReserve> foodReserves = new EnumMap<>(FoodType.class);

        kitchens.forEach((foodType, kitchen) -> foodReserves.put(foodType, kitchen.getFoodReserve()));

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

    public ServedPortion serve(Portion portion) {
        int received = kitchens.get(portion.foodType()).sendFoodToOccupant(portion.quantity());
        return portion.served(received);
    }

    public ServedMeal serveMeal(List<Portion> portions) {
        return new ServedMeal(portions.stream().map(this::serve).toList());
    }

    public boolean halfOrMoreExpires(int night) {
        int totalStock = 0;
        int totalExpiring = 0;

        for (FoodType foodType : FoodType.values()) {
            Kitchen kitchen = kitchens.get(foodType);

            totalStock += kitchen.getStockedQuantity();
            totalExpiring += kitchen.expiringQuantityAt(night);
        }
        if (totalStock == 0) {
            return false;
        }
        return totalExpiring * 2 >= totalStock;
    }

    @Override
    public PantryStatus statusAt(int night) {
        Set<FoodType> expiringFoodTypes = Arrays.stream(FoodType.values())
                .filter(foodType -> kitchens.get(foodType).hasExpiringAt(night))
                .collect(Collectors.toSet());

        return new PantryStatus(halfOrMoreExpires(night), expiringFoodTypes);
    }

    @Override
    public void prepare(KitchenAssignment kitchenAssignment) {
        for (FoodType foodType : FoodType.values()) {
            Kitchen kitchen = kitchens.get(foodType);

            int foodDemand = kitchenAssignment.demandFor(foodType);
            String keeper = kitchenAssignment.freshnessKeeperFor(foodType);
            List<Employee> cooks = kitchenAssignment.cooksFor(foodType);

            kitchen.startNewShift(foodDemand, cooks, keeper);
        }
    }

    public List<KitchenSummary> summarizeKitchens() {
        return kitchens.values()
                .stream()
                .map(Kitchen::summarize)
                .toList();
    }

    public Map<FoodType, Kitchen> getKitchens() {
        return Collections.unmodifiableMap(kitchens);
    }
}
