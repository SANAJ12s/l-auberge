package ca.ulaval.glo4002.inn.domain;

import java.util.ArrayList;
import java.util.List;

import ca.ulaval.glo4002.inn.domain.pantry.Pantry;
import ca.ulaval.glo4002.inn.domain.pantry.ProcessedOrder;
import ca.ulaval.glo4002.inn.domain.pantry.Subscription;
import ca.ulaval.glo4002.inn.domain.rooms.Rooms;
import ca.ulaval.glo4002.inn.domain.rooms.actions.RoomConfiguration;
import ca.ulaval.glo4002.inn.domain.rooms.actions.RoomReconfiguration;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.RejectedRooms;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Status;
import ca.ulaval.glo4002.inn.domain.travellers.ExistanceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.Traveller;
import ca.ulaval.glo4002.inn.domain.travellers.Travellers;
import ca.ulaval.glo4002.inn.domain.travellers.actions.DemandStayAction;
import ca.ulaval.glo4002.inn.domain.travellers.stays.Stay;

public class Inn {

    private int currentNight;
    private final Pantry pantry;
    private final Rooms rooms;
    private final RejectedRooms rejectedRooms;
    private final Travellers travellers;
    private final List<Action> pendingActions;

    public Inn(int currentNight, Pantry pantry, Rooms rooms, RejectedRooms rejectedRooms, Travellers travellers,
            List<Action> pendingActions) {
        this.currentNight = currentNight;
        this.pantry = pantry;
        this.rooms = rooms;
        this.rejectedRooms = rejectedRooms;
        this.travellers = travellers;
        this.pendingActions = pendingActions;
    }

    public Inn(int currentNight, Pantry pantry, Rooms rooms, RejectedRooms rejectedRooms, Travellers travellers) {
        this.currentNight = currentNight;
        this.pantry = pantry;
        this.rooms = rooms;
        this.travellers = travellers;
        this.pendingActions = new ArrayList<>();
        this.rejectedRooms = rejectedRooms;
    }

    public Inn() {
        this.currentNight = 0;
        this.pantry = new Pantry();
        this.rooms = new Rooms();
        this.travellers = new Travellers();
        this.pendingActions = new ArrayList<>();
        this.rejectedRooms = new RejectedRooms();
    }

    public int getCurrentNight() {
        return currentNight;
    }

    public int executeNight() {
        currentNight++;
        ActionContext context = new ActionContext(currentNight, pantry, rooms, rejectedRooms, travellers);
        for (Action action : pendingActions) {
            action.execute(context);
        }
        pendingActions.clear();
        processConsequences();
        return currentNight;
    }

    private void processConsequences() {
        welcomeWaitingTravellers();
        pantry.stockDeliveries(currentNight);
        pantry.discardExpired(currentNight);
        checkoutOccupants();
        billOccupants();
    }

    public void addRoom(RoomConfiguration roomConfig) {
        pendingActions.add(roomConfig);
    }

    public void reconfigureRoom(RoomReconfiguration roomReconfig) {
        pendingActions.add(roomReconfig);
    }

    public void configureStay(DemandStayAction demandStayAction) {
        pendingActions.add(demandStayAction);
    }

    public void addAction(Action action) {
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
        return travellers.findTraveller(existanceNumber);
    }

    private void welcomeWaitingTravellers() {
        for (Traveller traveller : travellers.values()) {
            Stay stay = traveller.findStayStartingAt(currentNight);
            if (stay != null) {
                stay.setStatus(Status.ACTIVE);
            }
        }
    }

    private void checkoutOccupants() {
        for (Traveller traveller : travellers.values()) {
            Stay stay = traveller.findStayEndingAt(currentNight);
            if (stay != null) {
                stay.setStatus(Status.ENDED);
                rooms.get(stay.getRoomNumber()).releasePlace(traveller.getExistanceNumber());
            }
        }
    }

    private void billOccupants() {
        for (Traveller traveller : travellers.values()) {
            Stay stay = traveller.findStaySpentAt(currentNight);
            if (stay != null) {
                stay.addNightlyFeeToBilledAmount();
            }
        }
    }
}
