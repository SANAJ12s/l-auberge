package ca.ulaval.glo4002.inn.application;

import java.util.List;

import ca.ulaval.glo4002.inn.domain.Inn;
import ca.ulaval.glo4002.inn.domain.InnRepository;
import ca.ulaval.glo4002.inn.domain.pantry.*;
import jakarta.inject.Inject;

public class InnService {

    private InnRepository repository;

    @Inject
    public InnService(InnRepository repository) {
        this.repository = repository;
    }

    public int executeNight() {
        Inn inn = repository.getInn();
        int newCurrentNight = inn.executeNight();
        repository.save(inn);

        return newCurrentNight;
    }

    public int getInnState() {
        Inn inn = repository.getInn();
        return inn.getCurrentNight();
    }

    public void processOrder(PlacedOrder order) {
        Inn inn = repository.getInn();

        inn.placedOrder(order);
        repository.save(inn);
    }

    public List<ProcessedOrder> getOrders() {
        return repository.getInn().getOrders();
    }

    public Pantry getPantry() {
        Inn inn = repository.getInn();
        return inn.getPantry();
    }

    public void createSubscription(String subscriptionName, FoodType foodType, int quantity, int period) {
        Inn inn = repository.getInn();
        inn.addSubscriptionAction(new SubscriptionAction(subscriptionName, foodType, quantity, period));
        repository.save(inn);
    }

    public List<Subscription> getSubscriptions() {
        return repository.getInn().getSubscriptions();
    }

    public void cancelSubscription(String subscriptionName) {
        Inn inn = repository.getInn();

        inn.addSubscriptionCancellation(subscriptionName);
        repository.save(inn);
    }
}
