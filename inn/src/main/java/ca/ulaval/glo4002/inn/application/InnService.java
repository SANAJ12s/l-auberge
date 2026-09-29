package ca.ulaval.glo4002.inn.application;

import java.util.List;

import ca.ulaval.glo4002.inn.domain.Inn;
import ca.ulaval.glo4002.inn.domain.InnRepository;
import ca.ulaval.glo4002.inn.domain.pantry.Pantry;
import ca.ulaval.glo4002.inn.domain.pantry.PlacedOrder;
import ca.ulaval.glo4002.inn.domain.pantry.ProcessedOrder;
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

    public Pantry getPantry(){
        Inn inn = repository.getInn();
        return inn.getPantry();
    }
}
