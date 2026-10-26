package ca.ulaval.glo4002.inn.infrastructure.sql.pantry;

public record ShipmentRow(String foodType, int quantity, int stockedAtNight, Integer discardedAtNight) {
}
