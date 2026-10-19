package ca.ulaval.glo4002.inn.application;

import java.util.List;

import ca.ulaval.glo4002.inn.domain.Inn;
import ca.ulaval.glo4002.inn.domain.InnRepository;
import ca.ulaval.glo4002.inn.domain.NoNightExecutedException;
import ca.ulaval.glo4002.inn.domain.nightLog.ConsulateGateway;
import ca.ulaval.glo4002.inn.domain.pantry.Pantry;
import ca.ulaval.glo4002.inn.domain.pantry.ProcessedOrder;
import ca.ulaval.glo4002.inn.domain.pantry.Subscription;
import ca.ulaval.glo4002.inn.domain.pantry.actions.CancelSubscriptionAction;
import ca.ulaval.glo4002.inn.domain.pantry.actions.PlaceOrderAction;
import ca.ulaval.glo4002.inn.domain.pantry.actions.SubscribeAction;
import ca.ulaval.glo4002.inn.domain.rooms.Rooms;
import ca.ulaval.glo4002.inn.domain.rooms.actions.ConfigureRoomAction;
import ca.ulaval.glo4002.inn.domain.rooms.actions.ReconfigureRoomAction;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.RejectedRooms;
import ca.ulaval.glo4002.inn.domain.travellers.ExistanceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.Traveller;
import ca.ulaval.glo4002.inn.domain.travellers.actions.DemandStayAction;
import ca.ulaval.glo4002.inn.interfaces.rest.LastNightSummary;
import jakarta.inject.Inject;

public class InnService {

    private InnRepository repository;
    private ConsulateGateway consulateGateway;

    @Inject
    public InnService(InnRepository repository, ConsulateGateway consulateGateway) {
        this.repository = repository;
        this.consulateGateway = consulateGateway;
    }

    public int executeNight() {
        Inn inn = repository.getInn();
        int newCurrentNight = inn.executeNight();
        repository.save(inn);
        consulateGateway.transmitNightLog(inn.getLastNightLog());

        return newCurrentNight;
    }

    public int getInnState() {
        Inn inn = repository.getInn();
        return inn.getCurrentNight();
    }

    public void processOrder(PlaceOrderAction order) {
        Inn inn = repository.getInn();

        inn.addPendingAction(order);
        repository.save(inn);
    }

    public List<ProcessedOrder> getOrders() {
        return repository.getInn().getOrders();
    }

    public Pantry getPantry() {
        Inn inn = repository.getInn();
        return inn.getPantry();
    }

    public void createSubscription(SubscribeAction action) {
        Inn inn = repository.getInn();

        inn.addPendingAction(action);
        repository.save(inn);
    }

    public List<Subscription> getSubscriptions() {
        return repository.getInn().getSubscriptions();
    }

    public void cancelSubscription(CancelSubscriptionAction action) {
        Inn inn = repository.getInn();

        inn.addPendingAction(action);
        repository.save(inn);
    }

    public void addRoom(ConfigureRoomAction roomConfig) {
        Inn inn = repository.getInn();
        inn.addPendingAction(roomConfig);
        repository.save(inn);
    }

    public void reconfigureRoom(ReconfigureRoomAction roomReconfig) {
        Inn inn = repository.getInn();
        inn.addPendingAction(roomReconfig);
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
        inn.addPendingAction(demandStayAction);
        repository.save(inn);
    }

    public Traveller getTraveller(String existenceNumber) {
        Inn inn = repository.getInn();
        ExistanceNumber number = new ExistanceNumber(existenceNumber);
        return inn.getTraveller(number);
    }

    public LastNightSummary getLastNight() {
        Inn inn = repository.getInn();
        if (inn.getCurrentNight() == 0) {
            throw new NoNightExecutedException();
        }
        return inn.getLastNightSummary();
    }
}
