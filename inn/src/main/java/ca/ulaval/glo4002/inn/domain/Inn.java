package ca.ulaval.glo4002.inn.domain;

import java.util.List;
import java.util.Map;

import ca.ulaval.glo4002.inn.domain.lastNightSummary.DeparturesSummary;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.LastNightSummary;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.ServingsSummary;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.ShiftSummary;
import ca.ulaval.glo4002.inn.domain.nightLog.FactLog;
import ca.ulaval.glo4002.inn.domain.nightLog.NightLog;
import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.pantry.Pantry;
import ca.ulaval.glo4002.inn.domain.pantry.ProcessedOrder;
import ca.ulaval.glo4002.inn.domain.pantry.Subscription;
import ca.ulaval.glo4002.inn.domain.rooms.Dormitory;
import ca.ulaval.glo4002.inn.domain.rooms.LodgingOffice;
import ca.ulaval.glo4002.inn.domain.rooms.Room;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.RejectedRooms;
import ca.ulaval.glo4002.inn.domain.species.Metamorph;
import ca.ulaval.glo4002.inn.domain.species.StaffSpecies;
import ca.ulaval.glo4002.inn.domain.staff.StaffMembers;
import ca.ulaval.glo4002.inn.domain.staff.policy.staffing.StaffingStrategy;
import ca.ulaval.glo4002.inn.domain.travellers.*;
import ca.ulaval.glo4002.inn.domain.travellers.stays.RoomPackage;
import ca.ulaval.glo4002.inn.domain.travellers.stays.StayBreakdown;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.Amenity;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.rejections.RejectedAmenities;

public class Inn {

    private final FrontDesk frontDesk;

    private int currentNight;
    private final Pantry pantry;
    private final LodgingOffice lodgingOffice;
    private final TravellerRegistry travellerRegistry;
    private final StaffMembers staffMembers;
    private final RejectedAmenities rejectedAmenities;
    private final NightlyMetamorphosis nightlyMetamorphosis = new NightlyMetamorphosis();
    private LastNightSummary lastNightSummary;
    private NightLog lastNightLog;

    public Inn() {
        this(0, new Pantry(), new LodgingOffice(), new TravellerRegistry(), new StaffMembers(), new FrontDesk(), null);
    }

    public Inn(int currentNight, Pantry pantry, LodgingOffice lodgingOffice, TravellerRegistry travellerRegistry,
            StaffMembers staffMembers,
            FrontDesk frontDesk, LastNightSummary lastNightSummary) {
        this(currentNight, pantry, lodgingOffice, travellerRegistry, staffMembers, frontDesk, lastNightSummary,
                new RejectedAmenities());
    }

    public Inn(int currentNight, Pantry pantry, LodgingOffice lodgingOffice, TravellerRegistry travellerRegistry,
            StaffMembers staffMembers,
            FrontDesk frontDesk, LastNightSummary lastNightSummary, RejectedAmenities rejectedAmenities) {
        this.frontDesk = frontDesk;
        this.currentNight = currentNight;
        this.pantry = pantry;
        this.lodgingOffice = lodgingOffice;
        this.travellerRegistry = travellerRegistry;
        this.staffMembers = staffMembers;
        this.lastNightSummary = lastNightSummary;
        this.rejectedAmenities = rejectedAmenities;
    }

    public Inn copy() {
        return new Inn(currentNight, pantry.copy(), lodgingOffice.copy(), travellerRegistry.copy(),
                staffMembers.copy(), frontDesk.copy(), lastNightSummary, rejectedAmenities.copy());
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
        travellerRegistry.checkinWaitingTravellers(currentNight, lodgingOffice.getDormitory(), factLog);
        ShiftSummary shiftSummary = staffMembers.establishShift(staffingStrategy, lodgingOffice.getDormitory(),
                pantry, travellerRegistry, currentNight);
        pantry.stockDeliveries(currentNight);
        pantry.discardExpired(currentNight);
        TransformationSummary transformations = nightlyMetamorphosis.perform(travellerRegistry,
                lodgingOffice.getDormitory());
        ServingsSummary servingsSummary = travellerRegistry.serveOccupants(pantry, currentNight);
        DeparturesSummary departuresSummary = travellerRegistry.checkoutOccupants(currentNight,
                lodgingOffice.getDormitory(), factLog);
        travellerRegistry.billOccupants(currentNight);
        lastNightLog = new NightLog(currentNight, factLog);
        return new LastNightSummary(currentNight, servingsSummary, departuresSummary, shiftSummary,
                pantry.summarizeKitchens(), transformations);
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

    public LodgingOffice getLodgingOffice() {
        return lodgingOffice;
    }

    public Dormitory getDormitory() {
        return lodgingOffice.getDormitory();
    }

    public RejectedRooms getRejectedRooms() {
        return lodgingOffice.getRejectedRooms();
    }

    public RejectedAmenities getRejectedAmenities() {
        return rejectedAmenities;
    }

    public TravellerRegistry getTravellerRegistry() {
        return travellerRegistry;
    }

    public Traveller getTraveller(ExistenceNumber existenceNumber) {
        return travellerRegistry.findTraveller(existenceNumber);
    }

    public StayBreakdown breakdownStay(ExistenceNumber existenceNumber) {
        return getTraveller(existenceNumber).breakdownStay(currentNight);
    }

    public List<Traveller> getPresentTravellers() {
        return travellerRegistry.presentOrderByRoomPackage();
    }

    public Map<Traveller, Metamorph> findPresentMetamorphs() {
        return new MetamorphFinder().findMetamorphs(getPresentTravellers());
    }

    public boolean hasExecutedANight() {
        return currentNight > 0;
    }

    public LastNightSummary getLastNightSummary() {
        if (!hasExecutedANight()) {
            throw new NoNightExecutedException();
        }
        return lastNightSummary;
    }

    public StaffMembers getStaffMembers() {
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
        lodgingOffice.configureARoom(currentNight, room);
    }

    public void reconfigureRoom(Room room) {
        lodgingOffice.reconfigureARoom(currentNight, room);
    }

    public void requestAStay(TravellerInfo travellerInfo, RoomPackage roomPackage, int stayDuration) {
        requestAStay(travellerInfo, roomPackage, stayDuration, false);
    }

    public void requestAStay(TravellerInfo travellerInfo, RoomPackage roomPackage, int stayDuration,
            boolean privateRoom) {
        if (stayDuration < 1 || roomPackage == null) {
            return;
        }

        Traveller traveller = travellerRegistry.findOrCreateTraveller(travellerInfo);
        lodgingOffice.requestAStay(currentNight, traveller, roomPackage, stayDuration, privateRoom);
    }

    public void hireEmployee(String staffName, StaffSpecies species) {
        if (species == null) {
            return;
        }

        staffMembers.hire(staffName, species);
    }

    public void subscribeAmenity(ExistenceNumber existenceNumber, Amenity amenity) {
        if (amenity == null) {
            return;
        }

        travellerRegistry.subscribeAmenity(existenceNumber, amenity, currentNight, rejectedAmenities);
    }

}
