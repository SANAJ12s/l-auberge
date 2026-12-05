package ca.ulaval.glo4002.inn.domain.pantry;

public class Subscription {

    private final String name;
    private final FoodType foodType;
    private final int quantity;
    private final int period;
    private SubscriptionStatus status;
    private SubscriptionRefusal refusalReason;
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
        this.refusalReason = null;
        this.nextDeliveryNight = executionNight + period;
    }

    public Subscription(
            String name,
            FoodType foodType,
            int quantity,
            int period,
            SubscriptionStatus status,
            SubscriptionRefusal refusalReason,
            Integer nextDeliveryNight) {
        this.name = name;
        this.foodType = foodType;
        this.quantity = quantity;
        this.period = period;
        this.status = status;
        this.refusalReason = refusalReason;
        this.nextDeliveryNight = nextDeliveryNight;
    }

    public Subscription copy() {
        return new Subscription(name, foodType, quantity, period, status, refusalReason, nextDeliveryNight);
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

    public SubscriptionRefusal getRefusalReason() {
        return refusalReason;
    }

    public boolean isValid() {
        return quantity > 0 && period > 0;
    }

    public boolean isActive() {
        return status == SubscriptionStatus.ACTIVE;
    }

    public boolean isDueAt(int night) {
        return isActive() && nextDeliveryNight == night;
    }

    public void cancel() {
        status = SubscriptionStatus.CANCELLED;
        nextDeliveryNight = null;
    }

    public void refuse(SubscriptionRefusal reason) {
        status = SubscriptionStatus.REFUSED;
        refusalReason = reason;
        nextDeliveryNight = null;
    }

    public void deliverTo(Pantry pantry, int night) {
        pantry.stock(foodType, quantity, night);
        processDelivery();
    }

    public void processDelivery() {
        nextDeliveryNight += period;
    }
}
