package ca.ulaval.glo4002.inn.domain;

import java.util.List;

import ca.ulaval.glo4002.inn.domain.lastNightSummary.Departures;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.LastNightSummarySnapshotter;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.ShiftSummary;
import ca.ulaval.glo4002.inn.domain.nightLog.Facts;
import ca.ulaval.glo4002.inn.domain.nightLog.NightLog;
import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.pantry.Pantry;
import ca.ulaval.glo4002.inn.domain.pantry.ProcessedOrder;
import ca.ulaval.glo4002.inn.domain.pantry.Subscription;
import ca.ulaval.glo4002.inn.domain.rooms.Room;
import ca.ulaval.glo4002.inn.domain.rooms.Rooms;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.RejectedRooms;
import ca.ulaval.glo4002.inn.domain.rooms.settings.RoomPackage;
import ca.ulaval.glo4002.inn.domain.staff.EmployeeDispatcher;
import ca.ulaval.glo4002.inn.domain.staff.Staff;
import ca.ulaval.glo4002.inn.domain.staff.StaffingPolicy;
import ca.ulaval.glo4002.inn.domain.travellers.*;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.LastNightSummary;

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
    private final EmployeeDispatcher employeeDispatcher;
    private ShiftSummary shiftSummary = ShiftSummary.empty();
    private NightLog lastNightLog;

    public Inn(int currentNight, Pantry pantry, Dormitory dormitory, Travellers travellers,
               LastNightSummarySnapshotter lastNightSummarySnapshotter, Staff staff,
               EmployeeDispatcher employeeDispatcher) {
        this.frontDesk = new FrontDesk();
        this.currentNight = currentNight;
        this.pantry = pantry;
        this.dormitory = dormitory;
        this.travellers = travellers;
        this.lastNightSummarySnapshotter = lastNightSummarySnapshotter;
        this.staff = staff;
        this.employeeDispatcher = employeeDispatcher;
    }

    public Inn() {
        this.frontDesk = new FrontDesk();
        this.currentNight = 0;
        this.pantry = new Pantry();
        this.dormitory = new Dormitory();
        this.travellers = new Travellers();
        this.lastNightSummarySnapshotter = new LastNightSummarySnapshotter(pantry, departures);
        this.staff = new Staff();
        this.employeeDispatcher = new EmployeeDispatcher();
    }

    public Inn(int currentNight, Pantry pantry, Dormitory dormitory, Travellers travellers, Staff staff,
               FrontDesk frontDesk, LastNightSummary lastNightSummary) {
        this.frontDesk = frontDesk;
        this.currentNight = currentNight;
        this.pantry = pantry;
        this.dormitory = dormitory;
        this.travellers = travellers;
        this.lastNightSummarySnapshotter = new LastNightSummarySnapshotter(pantry, departures);
        this.staff = staff;
        this.employeeDispatcher = new EmployeeDispatcher();
        this.lastNightSummary = lastNightSummary;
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
        processConsequences(policy);

        lastNightSummary = snapshotLastNightSummary();

        return currentNight;
    }

    public LastNightSummary snapshotLastNightSummary() {
        return lastNightSummarySnapshotter.snapshotLastNightSummary(currentNight, shiftSummary);
    }

    private void executePendingActions() {
        for (Action action : frontDesk.actionsToExecute()) {
            action.execute(this);
        }
    }

    private void processConsequences(StaffingPolicy policy) {
        Facts facts = new Facts();
        travellers.checkinWaitingTravellers(currentNight, dormitory.getRooms(), departures, facts);
        shiftSummary = employeeDispatcher.establishShift(policy, staff, dormitory.getRooms(), pantry, travellers,
                currentNight); // prendrait strategy ??
        pantry.stockDeliveries(currentNight);
        pantry.discardExpired(currentNight);
        travellers.serveOccupants(pantry, currentNight);
        travellers.checkoutOccupants(currentNight, dormitory.getRooms(), departures, facts);
        travellers.billOccupants(currentNight);
        lastNightLog = new NightLog(currentNight, facts);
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
        staff.addEmployee(staffName, species);
    }

}
