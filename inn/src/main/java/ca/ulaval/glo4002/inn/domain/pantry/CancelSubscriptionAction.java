package ca.ulaval.glo4002.inn.domain.pantry;

import ca.ulaval.glo4002.inn.domain.Action;
import ca.ulaval.glo4002.inn.domain.ActionContext;

public class CancelSubscriptionAction implements Action {

    private final String subscriptionName;

    public CancelSubscriptionAction(String subscriptionName) {
        this.subscriptionName = subscriptionName;
    }

    @Override
    public void execute(ActionContext context) {
        context.pantry().cancelSubscription(subscriptionName);
    }
}
