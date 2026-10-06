package ca.ulaval.glo4002.inn.domain;

import java.util.ArrayList;
import java.util.List;

import ca.ulaval.glo4002.inn.domain.pantry.*;

public class Inn {

    private int currentNight;
    private Pantry pantry;
    private List<Action> pendingActions;

    public Inn(int currentNight, Pantry pantry) {
        this.currentNight = currentNight;
        this.pantry = pantry;
        this.pendingActions = new ArrayList<>();
    }

    public Inn() {
        this.currentNight = 0;
        this.pantry = new Pantry();
        this.pendingActions = new ArrayList<>();
    }

    public int getCurrentNight() {
        return currentNight;
    }

    public int executeNight() {
        currentNight++;
        ActionContext context = new ActionContext(currentNight, pantry);
        for (Action action : pendingActions) {
            action.execute(context);
        }
        pendingActions.clear();
        processConsequences();
        return currentNight;
    }

    private void processConsequences() {
        pantry.stockDeliveries(currentNight);
        pantry.discardExpired(currentNight);
    }

    public void placedOrder(PlacedOrder order) {
        pendingActions.add(order);
    }

    public List<ProcessedOrder> getOrders() {
        return this.pantry.getOrders();
    }

    public Pantry getPantry() {
        return pantry;
    }

    public void addSubscriptionAction(SubscriptionAction subscription) {
        pendingActions.add(subscription);
    }

    public List<Subscription> getSubscriptions() {
        return pantry.getSubscriptions();
    }

    public void cancelSubscription(CancelSubscriptionAction subscriptionCancellation) {
        pendingActions.add(subscriptionCancellation);
    }

    public void addSubscriptionCancellation(String subscriptionName) {
        pendingActions.add(new CancelSubscriptionAction(subscriptionName));
    }

}
