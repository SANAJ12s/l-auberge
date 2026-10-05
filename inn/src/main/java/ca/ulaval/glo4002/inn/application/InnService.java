package ca.ulaval.glo4002.inn.application;

import java.util.List;

import ca.ulaval.glo4002.inn.domain.Inn;
import ca.ulaval.glo4002.inn.domain.InnRepository;
import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.pantry.PlacedOrder;
import ca.ulaval.glo4002.inn.domain.pantry.ProcessedOrder;
import ca.ulaval.glo4002.inn.domain.pantry.Subscription;
import jakarta.inject.Inject;

public class InnService {

    private InnRepository repository;

    @Inject
    public InnService(InnRepository repository) {
        this.repository = repository;
    }

    public int executeNight() {
        Inn inn = repository.getInn();
        int newNight = inn.executeNight();
        repository.save(inn);

        return newNight;
    }

    public int getInnState() {
        Inn inn = repository.getInn();
        return inn.getCurrentNight();
    }

    public ProcessedOrder processOrder(PlacedOrder order) {
        Inn inn = repository.getInn();

        ProcessedOrder processedOrder = inn.processOrder(order);
        repository.save(inn);

        return processedOrder;
    }

    public List<ProcessedOrder> getOrders() {
        return repository.getInn().getOrders();
    }

    public void createSubscription(String subscriptionName, FoodType foodType, int quantity, int period) {
        Inn inn = repository.getInn();
        inn.addSubscription(new Subscription(subscriptionName, foodType, quantity, period, inn.getCurrentNight()));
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
