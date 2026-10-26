package ca.ulaval.glo4002.inn.domain.pantry.actions;

import ca.ulaval.glo4002.inn.domain.Action;
import ca.ulaval.glo4002.inn.domain.Inn;
import ca.ulaval.glo4002.inn.domain.pantry.FoodType;

public record SubscribeAction(
        String subscriptionName,
        FoodType foodType,
        int quantity,
        int period) implements Action {

    @Override
    public void execute(Inn inn) {
        inn.subscribe(subscriptionName, foodType, quantity, period);
    }
}
