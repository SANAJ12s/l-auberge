package ca.ulaval.glo4002.inn.domain.pantry.actions;

import ca.ulaval.glo4002.inn.domain.Action;
import ca.ulaval.glo4002.inn.domain.Inn;
import ca.ulaval.glo4002.inn.domain.pantry.FoodType;

public record PlaceOrderAction(
        FoodType foodType,
        int quantity,
        int deliveryDelay) implements Action {

    @Override
    public void execute(Inn inn) {
        inn.placeOrder(foodType, quantity, deliveryDelay);
    }
}
