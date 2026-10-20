package ca.ulaval.glo4002.inn.application;

import ca.ulaval.glo4002.inn.domain.InnFoodService;
import ca.ulaval.glo4002.inn.domain.InnRepository;
import ca.ulaval.glo4002.inn.domain.FrontDesk;
import ca.ulaval.glo4002.inn.domain.pantry.actions.CancelSubscriptionAction;
import ca.ulaval.glo4002.inn.domain.pantry.actions.PlaceOrderAction;
import ca.ulaval.glo4002.inn.domain.pantry.actions.SubscribeAction;

public class FoodService implements InnFoodService {

    private final FrontDesk frontDesk;

    public FoodService(InnRepository repository) {
        frontDesk = repository.getInn().getFrontDesk();
    }

    public void processOrder(PlaceOrderAction order) {
        frontDesk.addFoodAction(order);
    }

    public void createSubscription(SubscribeAction subscription) {
        frontDesk.addFoodAction(subscription);
    }

    public void cancelSubscription(CancelSubscriptionAction cancellation) {
        frontDesk.addFoodAction(cancellation);
    }
}
