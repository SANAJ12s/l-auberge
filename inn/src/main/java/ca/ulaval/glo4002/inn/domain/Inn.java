package ca.ulaval.glo4002.inn.domain;

import java.util.List;

import ca.ulaval.glo4002.inn.domain.lastNightSummary.LastNightSummary;
import ca.ulaval.glo4002.inn.domain.nightLog.FactLog;
import ca.ulaval.glo4002.inn.domain.nightLog.NightLog;
import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.pantry.Pantry;
import ca.ulaval.glo4002.inn.domain.pantry.ProcessedOrder;
import ca.ulaval.glo4002.inn.domain.pantry.Subscription;
import ca.ulaval.glo4002.inn.domain.rooms.Dormitory;
import ca.ulaval.glo4002.inn.domain.rooms.Room;
import ca.ulaval.glo4002.inn.domain.rooms.Rooms;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.RejectedRooms;
import ca.ulaval.glo4002.inn.domain.rooms.settings.RoomPackage;
import ca.ulaval.glo4002.inn.domain.species.StaffSpecies;
import ca.ulaval.glo4002.inn.domain.staff.StaffMembers;
import ca.ulaval.glo4002.inn.domain.staff.policy.staffing.StaffingStrategy;
import ca.ulaval.glo4002.inn.domain.travellers.*;
import ca.ulaval.glo4002.inn.domain.travellers.stays.StayBreakdown;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.Amenity;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.rejections.RejectedAmenities;

public class Inn {

    private final FrontDesk frontDesk;

    private int currentNight;
    private final Pantry pantry;
    private final Dormitory dormitory;
    private final TravellerRegistery travellerRegistery;
    private final StaffMembers staffMembers;
    private final RejectedAmenities rejectedAmenities;
    private final NightlyMetamorphosis nightlyMetamorphosis = new NightlyMetamorphosis();
    private LastNightSummary lastNightSummary;
    private NightLog lastNightLog;

    public Inn() {
        this(0, new Pantry(), new Dormitory(), new TravellerRegistery(), new StaffMembers(), new FrontDesk(), null);
    }

    public Inn(int currentNight, Pantry pantry, Dormitory dormitory, TravellerRegistery travellerRegistery,
            StaffMembers staffMembers,
            FrontDesk frontDesk, LastNightSummary lastNightSummary) {
        this(currentNight, pantry, dormitory, travellerRegistery, staffMembers, frontDesk, lastNightSummary,
                new RejectedAmenities());
    }

    public Inn(int currentNight, Pantry pantry, Dormitory dormitory, TravellerRegistery travellerRegistery,
            StaffMembers staffMembers,
            FrontDesk frontDesk, LastNightSummary lastNightSummary, RejectedAmenities rejectedAmenities) {
        this.frontDesk = frontDesk;
        this.currentNight = currentNight;
        this.pantry = pantry;
        this.dormitory = dormitory;
        this.travellerRegistery = travellerRegistery;
        this.staffMembers = staffMembers;
        this.lastNightSummary = lastNightSummary;
        this.rejectedAmenities = rejectedAmenities;
    }

    public int getCurrentNight() {
        return currentNight;
    }

    public NightLog getLastNightLog() {
        return lastNightLog;
    }

    public int executeNight(StaffingStrategy staffingStrategy) {
        currentNight++;

        executePendingActions();
        lastNightSummary = processConsequences(staffingStrategy);

        return currentNight;
    }

    private void executePendingActions() {
        for (Action action : frontDesk.actionsToExecute()) {
            action.execute(this);
        }
    }

    private LastNightSummary processConsequences(StaffingStrategy staffingStrategy) {
        FactLog factLog = new FactLog();
        travellerRegistery.checkinWaitingTravellers(currentNight, dormitory.getRooms(), factLog);
        staffMembers.establishShift(staffingStrategy, dormitory.getRooms(), pantry, travellerRegistery, currentNight);
        pantry.stockDeliveries(currentNight);
        pantry.discardExpired(currentNight);
        nightlyMetamorphosis.perform(travellerRegistery, dormitory.getRooms());
        travellerRegistery.serveOccupants(pantry, currentNight);
        travellerRegistery.checkoutOccupants(currentNight, dormitory.getRooms(), factLog);
        travellerRegistery.billOccupants(currentNight);
        lastNightLog = new NightLog(currentNight, factLog);
        return snapshotLastNightSummary();
    }

    private LastNightSummary snapshotLastNightSummary() {
        return new LastNightSummary(currentNight, travellerRegistery.getServings(), travellerRegistery.getDepartures(),
                staffMembers.getCurrentShift(), pantry.summarizeKitchens(),
                nightlyMetamorphosis.summarizeMetamorphoses());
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

    public void addAmenityAction(Action action) {
        frontDesk.addAmenityAction(action);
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

    public RejectedAmenities getRejectedAmenities() {
        return rejectedAmenities;
    }

    public TravellerRegistery getTravellers() {
        return travellerRegistery;
    }

    public Traveller getTraveller(ExistenceNumber existenceNumber) {
        return travellerRegistery.findTraveller(existenceNumber);
    }

    public StayBreakdown breakdownStay(ExistenceNumber existenceNumber) {
        return getTraveller(existenceNumber).breakdownStay(currentNight);
    }

    public List<Traveller> getPresentTravellers() {
        return travellerRegistery.presentOrderByRoomPackage();
    }

    public TransformationSummary summarizeMetamorphoses() {
        return nightlyMetamorphosis.summarizeMetamorphoses();
    }

    public LastNightSummary getLastNightSummary() {
        return lastNightSummary;
    }

    public StaffMembers getStaff() {
        return staffMembers;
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
        requestAStay(travellerInfo, roomPackage, stayDuration, false);
    }

    public void requestAStay(TravellerInfo travellerInfo, RoomPackage roomPackage, int stayDuration,
            boolean privateRoom) {
        if (stayDuration < 1 || roomPackage == null) {
            return;
        }

        Traveller traveller = travellerRegistery.findOrCreateTraveller(travellerInfo);
        dormitory.requestAStay(currentNight, traveller, roomPackage, stayDuration, privateRoom);
    }

    public void hireEmployee(String staffName, StaffSpecies species) {
        staffMembers.hire(staffName, species);
    }

    public void subscribeAmenity(ExistenceNumber existenceNumber, Amenity amenity) {
        if (amenity == null) {
            return;
        }

        travellerRegistery.subscribeAmenity(existenceNumber, amenity, currentNight, rejectedAmenities);
    }

}
