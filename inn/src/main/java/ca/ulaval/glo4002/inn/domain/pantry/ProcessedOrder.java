package ca.ulaval.glo4002.inn.domain.pantry;

public record ProcessedOrder(
        FoodType foodType,
        int quantity,
        int orderedAtNight,
        int deliveryNight) {

    public boolean isValid() {
        return foodType != FoodType.INVALID && quantity > 0 && deliveryNight >= orderedAtNight;
    }

    public boolean isDueAt(int night) {
        return deliveryNight == night;
    }

    public void deliverTo(Pantry pantry, int night) {
        pantry.stock(foodType, quantity, night);
    }
}
