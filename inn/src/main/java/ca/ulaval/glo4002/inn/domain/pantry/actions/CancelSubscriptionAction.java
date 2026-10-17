package ca.ulaval.glo4002.inn.domain.pantry.actions;

import ca.ulaval.glo4002.inn.domain.Action;
import ca.ulaval.glo4002.inn.domain.Inn;

public record CancelSubscriptionAction(String subscriptionName) implements Action {

    @Override
    public void execute(Inn inn) {
        inn.cancelSubscription(subscriptionName);
    }
}
