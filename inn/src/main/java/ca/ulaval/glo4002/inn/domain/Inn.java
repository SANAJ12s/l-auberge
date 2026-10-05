package ca.ulaval.glo4002.inn.domain;

import java.util.ArrayList;
import java.util.List;

import ca.ulaval.glo4002.inn.domain.pantry.*;

public class Inn {

    private int currentNight;
    private Pantry pantry;
    private List<Subscription> subscriptions;
    private List<Action> pendingActions;

    public Inn(int currentNight, Pantry pantry) {
        this.currentNight = currentNight;
        this.pantry = pantry;
        this.subscriptions = new ArrayList<>();
        this.pendingActions = new ArrayList<>();
    }

    public Inn() {
        this.currentNight = 0;
        this.pantry = new Pantry();
        this.subscriptions = new ArrayList<>();
        this.pendingActions = new ArrayList<>();
    }

    public int getCurrentNight() {
        return currentNight;
    }

    public int executeNight() {
        // autre action
        // Les conséquences de la nuit 🧛
        currentNight++;

        for (Action action : pendingActions) {
            action.execute(this);
        }

        pendingActions.clear();

        return currentNight;
    }

    public ProcessedOrder processOrder(PlacedOrder order) {
        ProcessedOrder processedOrder = new ProcessedOrder(
                order.foodType(),
                order.quantity(),
                currentNight,
                currentNight + order.deliveryDelay());
        this.pantry.addOrder(processedOrder);
        return processedOrder;
    }

    public List<ProcessedOrder> getOrders() {
        return this.pantry.getOrders();
    }

    public void addSubscription(Subscription newSubscription) {
        for (Subscription subscription : subscriptions) {
            if (subscription.getName().equals(newSubscription.getName())) {
                newSubscription.refuse(Subscription.NAME_ALREADY_USED);
                break;
            }
        }
        subscriptions.add(newSubscription);
    }

    public List<Subscription> getSubscriptions() {
        return subscriptions;
    }

    public void cancelSubscription(String subscriptionName) {
        for (Subscription subscription : subscriptions) {
            if (subscription.getName().equals(subscriptionName)) {
                subscription.cancel();
                return;
            }
        }
    }

    public void addSubscriptionCancellation(String subscriptionName) {
        pendingActions.add(new CancelSubscriptionAction(subscriptionName));
    }

}
