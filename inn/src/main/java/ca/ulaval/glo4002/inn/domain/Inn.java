package ca.ulaval.glo4002.inn.domain;

import java.util.List;

import ca.ulaval.glo4002.inn.domain.lastNightSummary.Departures;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.LastNightSummary;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.LastNightSummarySnapshotter;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.Shift;
import ca.ulaval.glo4002.inn.domain.nightLog.FactLog;
import ca.ulaval.glo4002.inn.domain.nightLog.NightLog;
import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.pantry.Pantry;
import ca.ulaval.glo4002.inn.domain.pantry.ProcessedOrder;
import ca.ulaval.glo4002.inn.domain.pantry.Subscription;
import ca.ulaval.glo4002.inn.domain.rooms.Room;
import ca.ulaval.glo4002.inn.domain.rooms.Rooms;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.RejectedRooms;
import ca.ulaval.glo4002.inn.domain.rooms.settings.RoomPackage;
import ca.ulaval.glo4002.inn.domain.staff.Staff;
import ca.ulaval.glo4002.inn.domain.staff.StaffingPolicy;
import ca.ulaval.glo4002.inn.domain.travellers.*;

public class Inn {

    private final FrontDesk frontDesk;

    private int currentNight;
    private final Pantry pantry;
    private final Dormitory dormitory;
    private final Travellers travellers;
    private final Departures departures = new Departures();
    private final LastNightSummarySnapshotter lastNightSummarySnapshotter;
    private final Staff staff;
    private LastNightSummary lastNightSummary;
    private NightLog lastNightLog;

    public Inn() {
        this(0, new Pantry(), new Dormitory(), new Travellers(), new Staff(), new FrontDesk(), null,
                new LastNightSummarySnapshotter());
    }

    public Inn(int currentNight, Pantry pantry, Dormitory dormitory, Travellers travellers, Staff staff,
            FrontDesk frontDesk, LastNightSummary lastNightSummary,
            LastNightSummarySnapshotter lastNightSummarySnapshotter) {
        this.frontDesk = frontDesk;
        this.currentNight = currentNight;
        this.pantry = pantry;
        this.dormitory = dormitory;
        this.travellers = travellers;
        this.staff = staff;
        this.lastNightSummary = lastNightSummary;
        this.lastNightSummarySnapshotter = lastNightSummarySnapshotter;
    }

    public int getCurrentNight() {
        return currentNight;
    }

    public NightLog getLastNightLog() {
        return lastNightLog;
    }

    public int executeNight(StaffingPolicy policy) {
        currentNight++;

        executePendingActions();
        lastNightSummary = processConsequences(policy);

        return currentNight;
    }

    private void executePendingActions() {
        for (Action action : frontDesk.actionsToExecute()) {
            action.execute(this);
        }
    }

    private LastNightSummary processConsequences(StaffingPolicy policy) {
        FactLog factLog = new FactLog();
        travellers.checkinWaitingTravellers(currentNight, dormitory.getRooms(), departures, factLog);
        Shift shift = staff.establishShift(policy, dormitory.getRooms(), pantry, travellers, currentNight);
        pantry.stockDeliveries(currentNight);
        pantry.discardExpired(currentNight);
        travellers.serveOccupants(pantry, currentNight);
        travellers.checkoutOccupants(currentNight, dormitory.getRooms(), departures, factLog);
        travellers.billOccupants(currentNight);
        lastNightLog = new NightLog(currentNight, factLog);
        return lastNightSummarySnapshotter.snapshotLastNightSummary(currentNight, pantry, departures, shift);
    }

    public void addFoodAction(Action action) {
        frontDesk.addFoodAction(action);
    }

    public void addRoomAction(Action action) {
        frontDesk.addRoomAction(action);
    }

    public void addEmployeeAction(Action action) {
        frontDesk.addEmploymentAction(action);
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

    public Dormitory getDormitory() {
        return dormitory;
    }

    public Rooms getRooms() {
        return dormitory.getRooms();
    }

    public RejectedRooms getRejectedRooms() {
        return dormitory.getRejectedRooms();
    }

    public Travellers getTravellers() {
        return travellers;
    }

    public Traveller getTraveller(ExistenceNumber existenceNumber) {
        return travellers.findTraveller(existenceNumber);
    }

    public List<Traveller> getPresentTravellers() {
        return travellers.presentOrderByRoomPackage();
    }

    public LastNightSummary getLastNightSummary() {
        return lastNightSummary;
    }

    public Staff getStaff() {
        return staff;
    }

    public FrontDesk getFrontDesk() {
        return frontDesk;
    }

    public void cancelSubscription(String subscriptionName) {
        pantry.cancelSubscription(subscriptionName);
    }

    public void subscribe(String subscriptionName, FoodType foodType, int quantity, int period) {
        Subscription subscription = new Subscription(subscriptionName, foodType, quantity, period,
                currentNight);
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
        if (stayDuration < 1 || roomPackage == null) {
            return;
        }

        Traveller traveller = travellers.findOrCreateTraveller(travellerInfo);
        dormitory.requestAStay(currentNight, traveller, roomPackage, stayDuration);
    }

    public void hireEmployee(String staffName, Species species) {
        staff.hire(staffName, species);
    }

}
