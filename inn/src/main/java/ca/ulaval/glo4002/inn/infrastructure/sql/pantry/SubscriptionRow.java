package ca.ulaval.glo4002.inn.infrastructure.sql.pantry;

public record SubscriptionRow(String name, String foodType, int quantity, int period, String status,
        String refusalReason, Integer nextDeliveryNight) {
}
