package ca.ulaval.glo4002.inn.infrastructure.sql.pantry;

public record ProcessedOrderRow(String foodType, int quantity, int orderedAtNight, int deliveryNight) {
}
