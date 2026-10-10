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

    public void processOrder(OrderAction order) {
        Inn inn = repository.getInn();

        inn.addAction(order);
        repository.save(inn);
    }

    public List<ProcessedOrder> getOrders() {
        return repository.getInn().getOrders();
    }

    public Pantry getPantry() {
        Inn inn = repository.getInn();
        return inn.getPantry();
    }

    public void createSubscription(SubscriptionAction action) {
        Inn inn = repository.getInn();

        inn.addAction(action);
        repository.save(inn);
    }

    public List<Subscription> getSubscriptions() {
        return repository.getInn().getSubscriptions();
    }

    public void cancelSubscription(CancelSubscriptionAction action) {
        Inn inn = repository.getInn();

        inn.addAction(action);
        repository.save(inn);
    }
}
