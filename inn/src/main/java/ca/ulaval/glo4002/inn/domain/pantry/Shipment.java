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

    public boolean isInStock() {
        return discardedAtNight == null;
    }

    public boolean isExpiredAt(int night, FoodType foodType) {
        return isInStock() && night >= stockedAtNight + foodType.getShelfLifeInNights();
    }

    public void discard(int night) {
        this.discardedAtNight = night;
    }

    public int take(int requestedQuantity) {
        if (!isInStock()) {
            return 0;
        }
        int takenQuantity = Math.min(quantity, requestedQuantity);
        quantity -= takenQuantity;
        return takenQuantity;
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
