package ca.ulaval.glo4002.inn.domain.pantry.actions;

import ca.ulaval.glo4002.inn.domain.Action;
import ca.ulaval.glo4002.inn.domain.ActionContext;
import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.pantry.ProcessedOrder;

public record PlaceOrderAction(
        FoodType foodType,
        int quantity,
        int deliveryDelay) implements Action {

    @Override
    public void execute(ActionContext context) {
        if (!isValid()) {
            return;
        }
        int night = context.night();
        context.pantry().addOrder(new ProcessedOrder(foodType, quantity, night, night + deliveryDelay));
    }

    private boolean isValid() {
        return foodType != FoodType.INVALID && quantity > 0 && deliveryDelay >= 0;
    }
}
