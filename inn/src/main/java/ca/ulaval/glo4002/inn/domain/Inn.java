package ca.ulaval.glo4002.inn.domain;

import java.util.List;

import ca.ulaval.glo4002.inn.domain.lastNightSummary.Departures;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.LastNightSummarySnapshotter;
import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.pantry.Pantry;
import ca.ulaval.glo4002.inn.domain.pantry.ProcessedOrder;
import ca.ulaval.glo4002.inn.domain.pantry.Subscription;
import ca.ulaval.glo4002.inn.domain.rooms.Room;
import ca.ulaval.glo4002.inn.domain.rooms.Rooms;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.RejectedRooms;
import ca.ulaval.glo4002.inn.domain.rooms.settings.RoomPackage;
import ca.ulaval.glo4002.inn.domain.travellers.*;
import ca.ulaval.glo4002.inn.interfaces.rest.LastNightSummary;

public class Inn {

    private final FrontDesk frontDesk = new FrontDesk();
    private final Dormitory dormitory = new Dormitory();

    private int currentNight;
    private final Pantry pantry;
    private final Travellers travellers;
    private final Departures departures = new Departures();
    private LastNightSummary lastNightSummary;
    private final LastNightSummarySnapshotter lastNightSummarySnapshotter;

    public Inn(int currentNight, Pantry pantry, Rooms rooms, RejectedRooms rejectedRooms, Travellers travellers,
            LastNightSummarySnapshotter lastNightSummarySnapshotter) {
        this.currentNight = currentNight;
        this.pantry = pantry;
        this.travellers = travellers;
        this.lastNightSummarySnapshotter = lastNightSummarySnapshotter;
    }

    public Inn() {
        this.currentNight = 0;
        this.pantry = new Pantry();
        this.travellers = new Travellers();
        this.lastNightSummarySnapshotter = new LastNightSummarySnapshotter(pantry, departures, currentNight);
    }

    public int getCurrentNight() {
        return currentNight;
    }

    public int executeNight() {
        lastNightSummary = snapshotLastNightSummary();
        currentNight++;

        for (Action action : frontDesk.actionsToExecute()) {
            action.execute(this);
        }

        processConsequences();
        return currentNight;
    }

    public LastNightSummary snapshotLastNightSummary() {
        return lastNightSummarySnapshotter.snapshotLastNightSummary(currentNight);
    }

    private void processConsequences() {
        travellers.welcomeWaitingTravellers(currentNight, departures);
        pantry.stockDeliveries(currentNight);
        pantry.discardExpired(currentNight);
        travellers.serveOccupants(pantry, currentNight);
        travellers.checkoutOccupants(currentNight, dormitory.getRooms(), departures);
        travellers.billOccupants(currentNight);
    }

    public FrontDesk getFrontDesk() {
        return frontDesk;
    }

    public List<ProcessedOrder> getOrders() {
        return pantry.getOrders();
    }

    public Pantry getPantry() {
        return pantry;
    }

    public List<Subscription> getSubscriptions() {
        return pantry.getSubscriptions();
    }

    public Rooms getRooms() {
        return dormitory.getRooms();
    }

    public RejectedRooms getRejectedRooms() {
        return dormitory.getRejectedRooms();
    }

    public Traveller getTraveller(ExistenceNumber existenceNumber) {
        return travellers.findTraveller(existenceNumber);
    }

    public LastNightSummary getLastNightSummary() {
        return lastNightSummary;
    }

    public void cancelSubscription(String subscriptionName) {
        pantry.cancelSubscription(subscriptionName);
    }

    public void subscribe(String subscriptionName, FoodType foodType, int quantity, int period) {
        Subscription subscription = new Subscription(subscriptionName, foodType, quantity, period, currentNight);
        pantry.addSubscription(subscription);
    }

    public void placeOrder(FoodType foodType, int quantity, int deliveryDelay) {
        ProcessedOrder processedOrder = new ProcessedOrder(foodType, quantity, currentNight,
                currentNight + deliveryDelay);
        pantry.addOrder(processedOrder);
    }

    public void configureRoom(Room room) {
        dormitory.configureARoom(currentNight, room);
    }

    public void reconfigureRoom(Room room) {
        dormitory.reconfigureARoom(currentNight, room);
    }

    public void requestAStay(TravellerInfo travellerInfo, RoomPackage roomPackage, int stayDuration) {
        Traveller traveller = registerTraveller(travellerInfo);

        dormitory.requestAStay(currentNight, traveller, roomPackage, stayDuration);
    }

    private Traveller registerTraveller(TravellerInfo travellerInfo) {
        return new Traveller(
                new ExistenceNumber(travellerInfo.existenceNumber()),
                new TravellerName(travellerInfo.travellerName()),
                Species.fromString(travellerInfo.species()),
                new TravellerMassKg(travellerInfo.massKg()),
                HomeDimension.fromString(travellerInfo.homeDimension()));
    }
}
