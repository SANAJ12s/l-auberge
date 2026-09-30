package ca.ulaval.glo4002.inn.domain.pantry;

import ca.ulaval.glo4002.inn.domain.Action;
import ca.ulaval.glo4002.inn.domain.ActionContext;

public record PlacedOrder(
        FoodType foodType,
        int quantity,
        int deliveryDelay) implements Action {

    @Override
    public void execute(ActionContext context) {
        int night = context.night();
        context.pantry().addOrder(new ProcessedOrder(foodType, quantity, night, night + deliveryDelay));
    }
}
