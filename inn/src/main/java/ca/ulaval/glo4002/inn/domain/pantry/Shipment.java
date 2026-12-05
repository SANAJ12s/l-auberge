package ca.ulaval.glo4002.inn.domain.pantry;

public class Shipment {

    private int quantity;
    private final int stockedAtNight;
    private Integer discardedAtNight;

    public Shipment(int quantity, int stockedAtNight) {
        this.quantity = quantity;
        this.stockedAtNight = stockedAtNight;
        this.discardedAtNight = null;
    }

    public Shipment(int quantity, int stockedAtNight, Integer discardedAtNight) {
        this.quantity = quantity;
        this.stockedAtNight = stockedAtNight;
        this.discardedAtNight = discardedAtNight;
    }

    public Shipment copy() {
        return new Shipment(quantity, stockedAtNight, discardedAtNight);
    }

    public boolean isInStock() {
        return discardedAtNight == null;
    }

    public int discardIfExpiredAt(int night, FoodType foodType) {
        if (!isExpiredAt(night, foodType)) {
            return 0;
        }
        discardedAtNight = night;
        return quantity;
    }

    public int expiringQuantityAt(int night, FoodType foodType) {
        return isExpiredAt(night, foodType) ? quantity : 0;
    }

    public int take(int requestedQuantity) {
        if (!isInStock()) {
            return 0;
        }
        int takenQuantity = Math.min(quantity, requestedQuantity);
        quantity -= takenQuantity;
        return takenQuantity;
    }

    private boolean isExpiredAt(int night, FoodType foodType) {
        return isInStock() && night >= stockedAtNight + foodType.getShelfLifeInNights();
    }

    public int getQuantity() {
        return quantity;
    }

    public int getStockedAtNight() {
        return stockedAtNight;
    }

    public Integer getDiscardedAtNight() {
        return discardedAtNight;
    }
}
