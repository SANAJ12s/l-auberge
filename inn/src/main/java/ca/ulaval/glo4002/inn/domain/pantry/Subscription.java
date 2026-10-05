package ca.ulaval.glo4002.inn.domain.pantry;

public class Subscription {

    private final String name;
    private final FoodType foodType;
    private final int quantity;
    private final int period;
    private SubscriptionStatus status;
    private Integer nextDeliveryNight;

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
        this.status = SubscriptionStatus.ACTIVE;
        this.nextDeliveryNight = executionNight + period;
    }

    public Integer getNextDeliveryNight() {
        return nextDeliveryNight;
    }

    public SubscriptionStatus getStatus() {
        return status;
    }

    public String getName() {
        return name;
    }

    public FoodType getFoodType() {
        return foodType;
    }

    public int getQuantity() {
        return quantity;
    }

    public int getPeriod() {
        return period;
    }

    public void cancel() {
        status = SubscriptionStatus.CANCELLED;
        nextDeliveryNight = null;
    }

    public void processDelivery() {
        nextDeliveryNight += period;
    }
}
