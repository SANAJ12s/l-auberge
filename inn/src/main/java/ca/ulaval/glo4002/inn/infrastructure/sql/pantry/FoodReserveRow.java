package ca.ulaval.glo4002.inn.infrastructure.sql.pantry;

public record FoodReserveRow(String foodType, int maxCapacity, int stockedQuantity, int totalDiscarded,
        int totalOverflowed) {
}
