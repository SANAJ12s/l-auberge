package ca.ulaval.glo4002.inn.domain.pantry;

public class Subscription {

    private final String name;
    private final FoodType foodType;
    private final int quantity;
    private final int period;
    private Integer nextDeliveryNight;
    private SubscriptionStatus status;

    public Subscription(
            String name,
            FoodType foodType,
            int quantity,
            int period,
            int executionNight) {
        this.name = name;
        this.foodType = foodType;
        this.quantity = quantity;
        this.period = period;
        this.nextDeliveryNight = executionNight + period;
        this.status = SubscriptionStatus.ACTIVE;
    }

    public Integer getNextDeliveryNight() {
        return nextDeliveryNight;
    }

    public SubscriptionStatus getStatus() {
        return status;
    }

    public void cancel() {
        status = SubscriptionStatus.CANCELLED;
        nextDeliveryNight = null;
    }

    public void processDelivery() {
        nextDeliveryNight += period;

    }
}
