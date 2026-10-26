package ca.ulaval.glo4002.inn.application;

import ca.ulaval.glo4002.inn.domain.Inn;
import ca.ulaval.glo4002.inn.domain.InnFoodService;
import ca.ulaval.glo4002.inn.domain.InnRepository;
import ca.ulaval.glo4002.inn.domain.pantry.actions.CancelSubscriptionAction;
import ca.ulaval.glo4002.inn.domain.pantry.actions.PlaceOrderAction;
import ca.ulaval.glo4002.inn.domain.pantry.actions.SubscribeAction;
import jakarta.inject.Inject;

public class FoodService implements InnFoodService {

    private final InnRepository repository;

    @Inject
    public FoodService(InnRepository repository) {
        this.repository = repository;
    }

    @Override
    public void processOrder(PlaceOrderAction order) {
        Inn inn = repository.getInn();
        inn.getFrontDesk().addFoodAction(order);
        repository.save(inn);
    }

    @Override
    public void createSubscription(SubscribeAction subscription) {
        Inn inn = repository.getInn();
        inn.getFrontDesk().addFoodAction(subscription);
        repository.save(inn);
    }

    @Override
    public void cancelSubscription(CancelSubscriptionAction cancellation) {
        Inn inn = repository.getInn();
        inn.getFrontDesk().addFoodAction(cancellation);
        repository.save(inn);
    }
}
