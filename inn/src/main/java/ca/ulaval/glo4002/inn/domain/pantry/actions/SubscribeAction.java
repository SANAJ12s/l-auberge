package ca.ulaval.glo4002.inn.domain.pantry.actions;

import ca.ulaval.glo4002.inn.domain.Action;
import ca.ulaval.glo4002.inn.domain.ActionContext;
import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.pantry.Subscription;

public record SubscribeAction(
        String subscriptionName,
        FoodType foodType,
        int quantity,
        int period) implements Action {

    @Override
    public void execute(ActionContext context) {
        if (!isValid()) {
            return;
        }

        Subscription newSubscription = new Subscription(
                subscriptionName,
                foodType,
                quantity,
                period,
                context.night());
        if (context.pantry().hasActiveSubscription(subscriptionName)) {
            newSubscription.refuse(Subscription.NAME_ALREADY_USED);
        }
        context.pantry().addSubscription(newSubscription);
    }

    private boolean isValid() {
        return foodType != FoodType.INVALID && quantity > 0 && period > 0;
    }
}
