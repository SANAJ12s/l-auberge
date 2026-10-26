package ca.ulaval.glo4002.inn.application;

import ca.ulaval.glo4002.inn.domain.Inn;
import ca.ulaval.glo4002.inn.domain.InnRepository;
import ca.ulaval.glo4002.inn.domain.pantry.actions.CancelSubscriptionAction;
import ca.ulaval.glo4002.inn.domain.pantry.actions.PlaceOrderAction;
import ca.ulaval.glo4002.inn.domain.pantry.actions.SubscribeAction;
import jakarta.inject.Inject;

public class FoodService {

    private final InnRepository repository;

    @Inject
    public FoodService(InnRepository repository) {
        this.repository = repository;
    }

    public void processOrder(PlaceOrderAction order) {
        Inn inn = repository.getInn();
        inn.getFrontDesk().addFoodAction(order);
        repository.save(inn);
    }

    public void createSubscription(SubscribeAction subscription) {
        Inn inn = repository.getInn();
        inn.getFrontDesk().addFoodAction(subscription);
        repository.save(inn);
    }

    public void cancelSubscription(CancelSubscriptionAction cancellation) {
        Inn inn = repository.getInn();
        inn.getFrontDesk().addFoodAction(cancellation);
        repository.save(inn);
    }
}
