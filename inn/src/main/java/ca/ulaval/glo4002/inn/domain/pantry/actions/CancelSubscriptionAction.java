package ca.ulaval.glo4002.inn.domain.pantry.actions;

import ca.ulaval.glo4002.inn.domain.Action;
import ca.ulaval.glo4002.inn.domain.ActionContext;

public record CancelSubscriptionAction(String subscriptionName) implements Action {

    @Override
    public void execute(ActionContext context) {
        context.pantry().cancelSubscription(subscriptionName);
    }
}
