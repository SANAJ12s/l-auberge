package ca.ulaval.glo4002.inn.domain;

import java.util.Comparator;
import java.util.List;

import ca.ulaval.glo4002.inn.domain.lastNightSummary.Departures;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.FreshnessPolicy;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.LastNightSummarySnapshotter;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.Shift;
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
import ca.ulaval.glo4002.inn.domain.staff.Employee;
import ca.ulaval.glo4002.inn.domain.staff.EmployeeDispatcher;
import ca.ulaval.glo4002.inn.domain.staff.HouseKeeper;
import ca.ulaval.glo4002.inn.domain.staff.Staff;
import ca.ulaval.glo4002.inn.domain.staff.StaffingPolicy;
import ca.ulaval.glo4002.inn.domain.travellers.*;
import ca.ulaval.glo4002.inn.interfaces.rest.LastNightSummary;

public class Inn {

    private final FrontDesk frontDesk = new FrontDesk();

    private int currentNight;
    private final Pantry pantry;
    private final Dormitory dormitory;
    private final Travellers travellers;
    private final Departures departures = new Departures();
    private final LastNightSummarySnapshotter lastNightSummarySnapshotter;
    private final Staff staff;
    private LastNightSummary lastNightSummary;
    private EmployeeDispatcher employeeManager = new EmployeeDispatcher();
    private Shift shift = new Shift(null, null, List.of(), List.of(), List.of(), List.of());
    private NightLog lastNightLog;

    public Inn(int currentNight, Pantry pantry, Dormitory dormitory, Travellers travellers,
            LastNightSummarySnapshotter lastNightSummarySnapshotter, Staff staff) {
        this.currentNight = currentNight;
        this.pantry = pantry;
        this.dormitory = dormitory;
        this.travellers = travellers;
        this.lastNightSummarySnapshotter = lastNightSummarySnapshotter;
        this.staff = staff;
    }

    public Inn() {
        this.currentNight = 0;
        this.pantry = new Pantry();
        this.dormitory = new Dormitory();
        this.travellers = new Travellers();
        this.lastNightSummarySnapshotter = new LastNightSummarySnapshotter(pantry, departures);
        this.staff = new Staff();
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
        return lastNightSummarySnapshotter.snapshotLastNightSummary(currentNight, shift);
    }

    private void executePendingActions() {
        for (Action action : frontDesk.actionsToExecute()) {
            action.execute(this);
        }
    }

    private void processConsequences(StaffingPolicy policy) {
        Facts facts = new Facts();
        travellers.checkinWaitingTravellers(currentNight, departures, facts);
        assignEmployees(policy);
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

    public void addEmployeeAction(Action action)  { frontDesk.addEmploymentAction(action); }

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

    public List<Traveller> getPresentTravellers() {
        return travellers.presentOrderByRoomPackage();
    }

    public LastNightSummary getLastNightSummary() {
        return lastNightSummary;
    }

    public Staff getStaff(){ return staff; }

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

    public void hireEmployee(String staffName, Species species){
        staff.addEmployee(staffName, species);
    }

    public void assignEmployees(StaffingPolicy policy) {
        staff.forEach(Employee::startNight);
        List<String> exhausted = staff.stream()
                .filter(Employee::isExhausted)
                .map(Employee::getName)
                .sorted()
                .toList();
        List<Employee> available = staff.getAvailableEmployees();
        available.sort(Comparator.comparing(Employee::getName));
        Rooms rooms = dormitory.getRooms();
        List<HouseKeeper> housekeeping = List.of();
        FreshnessPolicy freshnessPolicy = null;
        switch (policy) {
            case HOUSEKEEPING_FIRST -> {
                housekeeping = employeeManager.assignHousekeeping(available, rooms);
                freshnessPolicy = employeeManager.assignKitchen(available, pantry, currentNight, travellers);
            }
            case KITCHEN_FIRST -> {
                freshnessPolicy = employeeManager.assignKitchen(available, pantry, currentNight, travellers);
                housekeeping = employeeManager.assignHousekeeping(available, rooms);
            }
        }
        List<String> resting = available.stream().map(Employee::getName).toList();
        staff.forEach(Employee::endNight);

        StaffingPolicy staffingPolicy = policy == StaffingPolicy.INVALID ? null : policy;
        shift = new Shift(staffingPolicy, freshnessPolicy, housekeeping, List.of(), resting, exhausted);
    }




}
