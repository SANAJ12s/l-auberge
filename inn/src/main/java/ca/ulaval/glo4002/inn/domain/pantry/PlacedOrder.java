package ca.ulaval.glo4002.inn.domain.pantry;

public record PlacedOrder(
        FoodType foodType,
        int quantity,
        int deliveryDelay) {
}
