package ca.ulaval.glo4002.inn.domain;

import java.util.ArrayList;
import java.util.List;

import ca.ulaval.glo4002.inn.domain.lastNightSummary.Departures;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.LastNightSummarySnapshotter;
import ca.ulaval.glo4002.inn.domain.nightLog.Facts;
import ca.ulaval.glo4002.inn.domain.nightLog.NightLog;
import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.pantry.Pantry;
import ca.ulaval.glo4002.inn.domain.pantry.ProcessedOrder;
import ca.ulaval.glo4002.inn.domain.pantry.Subscription;
import ca.ulaval.glo4002.inn.domain.rooms.Room;
import ca.ulaval.glo4002.inn.domain.rooms.RoomNumber;
import ca.ulaval.glo4002.inn.domain.rooms.Rooms;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.Operation;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.Reason;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.RejectedRooms;
import ca.ulaval.glo4002.inn.domain.rooms.settings.RoomPackage;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Status;
import ca.ulaval.glo4002.inn.domain.travellers.ExistanceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.Occupant;
import ca.ulaval.glo4002.inn.domain.travellers.Traveller;
import ca.ulaval.glo4002.inn.domain.travellers.Travellers;
import ca.ulaval.glo4002.inn.domain.travellers.exceptions.TravellerNotFoundException;
import ca.ulaval.glo4002.inn.domain.travellers.stays.RefusalReason;
import ca.ulaval.glo4002.inn.domain.travellers.stays.ReservedAtNight;
import ca.ulaval.glo4002.inn.domain.travellers.stays.Stay;
import ca.ulaval.glo4002.inn.domain.travellers.stays.StayDuration;
import ca.ulaval.glo4002.inn.interfaces.rest.LastNightSummary;

public class Inn {

    private int currentNight;
    private final Pantry pantry;
    private final Rooms rooms;
    private final RejectedRooms rejectedRooms;
    private final Travellers travellers;
    private final List<Action> pendingActions;
    private final Departures departures = new Departures();
    private LastNightSummary lastNightSummary;
    private LastNightSummarySnapshotter lastNightSummarySnapshoter;
    private NightLog lastNightLog;

    public Inn(int currentNight, Pantry pantry, Rooms rooms, RejectedRooms rejectedRooms, Travellers travellers,
            LastNightSummarySnapshotter lastNightSummarySnapshoter) {
        this.currentNight = currentNight;
        this.pantry = pantry;
        this.rooms = rooms;
        this.travellers = travellers;
        this.pendingActions = new ArrayList<>();
        this.rejectedRooms = rejectedRooms;
        this.lastNightSummarySnapshoter = lastNightSummarySnapshoter;
    }

    public Inn() {
        this.currentNight = 0;
        this.pantry = new Pantry();
        this.rooms = new Rooms();
        this.travellers = new Travellers();
        this.pendingActions = new ArrayList<>();
        this.rejectedRooms = new RejectedRooms();
        this.lastNightSummarySnapshoter = new LastNightSummarySnapshotter(pantry, departures, currentNight);
    }

    public int getCurrentNight() {
        return currentNight;
    }

    public NightLog getLastNightLog() {
        return lastNightLog;
    }

    public int executeNight() {
        lastNightSummary = snapshotLastNightSummary();

        currentNight++;
        for (Action action : pendingActions) {
            action.execute(this);
        }
        pendingActions.clear();
        processConsequences();
        return currentNight;
    }

    public LastNightSummary snapshotLastNightSummary() {
        return lastNightSummarySnapshoter.snapshotLastNightSummary(currentNight);
    }

    private void processConsequences() {
        Facts facts = new Facts();
        travellers.welcomeWaitingTravellers(currentNight, departures, facts);
        pantry.stockDeliveries(currentNight);
        pantry.discardExpired(currentNight);
        travellers.serveOccupants(pantry, currentNight);
        travellers.checkoutOccupants(currentNight, rooms, departures, facts);
        travellers.billOccupants(currentNight);
        lastNightLog = new NightLog(currentNight, facts);
    }

    public void addPendingAction(Action action) {
        pendingActions.add(action);
    }

    public List<ProcessedOrder> getOrders() {
        return this.pantry.getOrders();
    }

    public Pantry getPantry() {
        return pantry;
    }

    public List<Subscription> getSubscriptions() {
        return pantry.getSubscriptions();
    }

    public Rooms getRooms() {
        return rooms;
    }

    public RejectedRooms getRejectedRooms() {
        return rejectedRooms;
    }

    public Traveller getTraveller(ExistanceNumber existanceNumber) {
        Traveller traveller = travellers.findTraveller(existanceNumber);
        if (traveller == null) {
            throw new TravellerNotFoundException(existanceNumber.toString());
        }
        return traveller;
    }

    public LastNightSummary getLastNightSummary() {
        return lastNightSummary;
    }

    public void cancelSubscription(String subscriptionName) {
        pantry.cancelSubscription(subscriptionName);
    }

    public void subscribe(String subscriptionName, FoodType foodType,
            int quantity, int period) {
        if (foodType == FoodType.INVALID || quantity <= 0 || period <= 0) {
            return;
        }

        Subscription subscription = new Subscription(
                subscriptionName,
                foodType,
                quantity,
                period,
                currentNight);

        if (pantry.hasActiveSubscription(subscriptionName)) {
            subscription.refuse(Subscription.NAME_ALREADY_USED);
        }

        pantry.addSubscription(subscription);
    }

    public void placeOrder(FoodType foodType, int quantity, int deliveryDelay) {
        if (foodType == FoodType.INVALID || quantity <= 0 || deliveryDelay < 0) {
            return;
        }

        pantry.addOrder(new ProcessedOrder(
                foodType,
                quantity,
                currentNight,
                currentNight + deliveryDelay));
    }

    public void configureRoom(Room room) {
        if (!room.isValidRoom()) {
            return;
        }

        if (rooms.configIsRejectable(room)) {
            rejectedRooms.reject(
                    room,
                    currentNight,
                    Operation.SETUP,
                    Reason.ROOM_NUMBER_ALREADY_USED);
        } else {
            rooms.configure(room);
        }
    }

    public void reconfigureRoom(Room room) {
        if (!room.isValidRoom()) {
            return;
        }

        if (rooms.reconfigIsRejectable(room)) {
            rejectedRooms.reject(
                    room,
                    currentNight,
                    Operation.RECONFIGURE,
                    rooms.rejectionReason(room));
        } else {
            rooms.reconfigure(room);
        }
    }

    public void demandStay(Traveller traveller, RoomPackage roomPackage, int nights) {
        if (nights < 1 || roomPackage == null) {
            return;
        }

        Traveller knownTraveller = travellers.findOrCreateTraveller(traveller);
        Room room = rooms.findSuitableRoom(traveller.getSpecies());

        ReservedAtNight reservedAtNight = new ReservedAtNight(currentNight);
        StayDuration stayDuration = new StayDuration(nights);

        RoomNumber roomNumber = null;
        RefusalReason refusalReason = null;
        Status status = Status.BOOKED;

        if (room == null) {
            refusalReason = RefusalReason.NO_COMPATIBLE_ROOM;
            status = Status.REFUSED;
        } else if (knownTraveller.hasAlreadyBookedAStay()) {
            refusalReason = RefusalReason.ALREADY_STAYING;
            status = Status.REFUSED;
        } else {
            roomNumber = room.getRoomNumber();
            room.addOccupant(new Occupant(
                    traveller.getExistanceNumber(),
                    traveller.getTravellerName()));
        }

        Stay stay = new Stay(
                status,
                reservedAtNight,
                roomPackage,
                stayDuration,
                roomNumber,
                refusalReason);

        knownTraveller.addStay(stay);
    }
}
