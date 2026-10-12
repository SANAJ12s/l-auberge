package ca.ulaval.glo4002.inn.application;

import java.util.List;

import ca.ulaval.glo4002.inn.domain.Inn;
import ca.ulaval.glo4002.inn.domain.InnRepository;
import ca.ulaval.glo4002.inn.domain.pantry.CancelSubscriptionAction;
import ca.ulaval.glo4002.inn.domain.pantry.OrderAction;
import ca.ulaval.glo4002.inn.domain.pantry.Pantry;
import ca.ulaval.glo4002.inn.domain.pantry.ProcessedOrder;
import ca.ulaval.glo4002.inn.domain.pantry.Subscription;
import ca.ulaval.glo4002.inn.domain.pantry.SubscriptionAction;
import ca.ulaval.glo4002.inn.domain.rooms.Rooms;
import ca.ulaval.glo4002.inn.domain.rooms.actions.RoomConfiguration;
import ca.ulaval.glo4002.inn.domain.rooms.actions.RoomReconfiguration;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.RejectedRooms;
import ca.ulaval.glo4002.inn.domain.travellers.ExistanceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.Traveller;
import ca.ulaval.glo4002.inn.domain.travellers.actions.DemandStayAction;
import ca.ulaval.glo4002.inn.domain.travellers.exceptions.TravellerNotFoundException;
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

    public void addRoom(RoomConfiguration roomConfig) {
        Inn inn = repository.getInn();
        inn.addRoom(roomConfig);
        repository.save(inn);
    }

    public void reconfigureRoom(RoomReconfiguration roomReconfig) {
        Inn inn = repository.getInn();
        inn.reconfigureRoom(roomReconfig);
        repository.save(inn);
    }

    public Rooms getRooms() {
        Inn inn = repository.getInn();
        return inn.getRooms();
    }

    public RejectedRooms getRejectedRooms() {
        Inn inn = repository.getInn();
        return inn.getRejectedRooms();
    }

    public void configureStay(DemandStayAction demandStayAction) {
        Inn inn = repository.getInn();
        inn.configureStay(demandStayAction);
        repository.save(inn);
    }

    public Traveller getTraveller(String existenceNumber) {
        Inn inn = repository.getInn();
        ExistanceNumber number = new ExistanceNumber(existenceNumber);
        Traveller traveller = inn.getTraveller(number);
        if (traveller == null) {
            throw new TravellerNotFoundException(existenceNumber);
        }
        return traveller;
    }
}
