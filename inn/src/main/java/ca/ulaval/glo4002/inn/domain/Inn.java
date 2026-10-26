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

}
