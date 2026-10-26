package ca.ulaval.glo4002.inn.application;

import ca.ulaval.glo4002.inn.domain.Inn;
import ca.ulaval.glo4002.inn.domain.InnFoodService;
import ca.ulaval.glo4002.inn.domain.InnRepository;
import ca.ulaval.glo4002.inn.domain.pantry.actions.CancelSubscriptionAction;
import ca.ulaval.glo4002.inn.domain.pantry.actions.PlaceOrderAction;
import ca.ulaval.glo4002.inn.domain.pantry.actions.SubscribeAction;

public class FoodService implements InnFoodService {

    private final InnRepository repository;
    private final Inn inn;

    public FoodService(InnRepository repository) {
        this.repository = repository;
        this.inn = repository.getInn();
    }

    public void processOrder(PlaceOrderAction order) {
        inn.getFrontDesk().addFoodAction(order);
        repository.save(inn);
    }

    public void createSubscription(SubscribeAction subscription) {
        inn.getFrontDesk().addFoodAction(subscription);
        repository.save(inn);
    }

    public void cancelSubscription(CancelSubscriptionAction cancellation) {
        inn.getFrontDesk().addFoodAction(cancellation);
        repository.save(inn);
    }
}
