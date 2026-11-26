package ca.ulaval.glo4002.inn.domain.pantry;

public record ServedPortion(FoodType foodType, int required, int received) {

    public boolean isSatisfied() {
        return received >= required;
    }
}
