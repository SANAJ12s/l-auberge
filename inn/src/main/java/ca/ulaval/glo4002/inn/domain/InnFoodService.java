package ca.ulaval.glo4002.inn.domain;

import ca.ulaval.glo4002.inn.domain.pantry.actions.CancelSubscriptionAction;
import ca.ulaval.glo4002.inn.domain.pantry.actions.PlaceOrderAction;
import ca.ulaval.glo4002.inn.domain.pantry.actions.SubscribeAction;

public interface InnFoodService {

    void processOrder(PlaceOrderAction order);

    void createSubscription(SubscribeAction subscription);

    void cancelSubscription(CancelSubscriptionAction cancellation);
}
