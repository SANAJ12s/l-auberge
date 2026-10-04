package ca.ulaval.glo4002.inn.domain;

import java.util.List;

import ca.ulaval.glo4002.inn.domain.pantry.Pantry;
import ca.ulaval.glo4002.inn.domain.pantry.PlacedOrder;
import ca.ulaval.glo4002.inn.domain.pantry.ProcessedOrder;
import ca.ulaval.glo4002.inn.domain.pantry.Subscription;

import static ca.ulaval.glo4002.inn.domain.pantry.SubscriptionStatus.*;

public class Inn {

    private int currentNight;
    private Pantry pantry;
    private List<Subscription> subscriptions;
    private Integer lastSubscriptionDelivery;
    private Integer nextSubscrptionDelivery;

    public Inn(int currentNight, Pantry pantry) {
        this.currentNight = currentNight;
        this.pantry = pantry;
    }

    public Inn() {
        this.currentNight = 0;
        this.pantry = new Pantry();
    }

    public int getCurrentNight() {
        return currentNight;
    }

    public int executeNight() {
        // autre action
        // Les conséquences de la nuit 🧛
        return ++currentNight;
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

    public void addSubscription(Subscription subscription) {
        subscriptions.add(subscription);
    }

}
