package ca.ulaval.glo4002.inn.domain.pantry;

public record Portion(FoodType foodType, int quantity) {

    public ServedPortion served(int received) {
        return new ServedPortion(foodType, quantity, received);
    }
}
