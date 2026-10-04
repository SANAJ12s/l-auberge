package ca.ulaval.glo4002.inn.domain.pantry;

import ca.ulaval.glo4002.inn.domain.Action;
import ca.ulaval.glo4002.inn.domain.Inn;

public class CancelSubscriptionAction implements Action {

    private final String subscriptionName;

    public CancelSubscriptionAction(String subscriptionName) {
        this.subscriptionName = subscriptionName;
    }

    @Override
    public void execute(Inn inn) {
        inn.cancelSubscription(subscriptionName);
    }
}
