package ca.ulaval.glo4002.inn.domain;

import java.util.ArrayList;
import java.util.List;

import ca.ulaval.glo4002.inn.domain.pantry.Pantry;
import ca.ulaval.glo4002.inn.domain.pantry.PlacedOrder;
import ca.ulaval.glo4002.inn.domain.pantry.ProcessedOrder;
import ca.ulaval.glo4002.inn.domain.rooms.Rooms;
import ca.ulaval.glo4002.inn.domain.rooms.actions.RoomConfiguration;
import ca.ulaval.glo4002.inn.domain.rooms.actions.RoomReconfiguration;

public class Inn {

    private int currentNight;
    private final Pantry pantry;
    private final Rooms rooms;
    private final List<Action> pendingActions;


    public Inn(int currentNight, Pantry pantry, Rooms rooms, List<Action> pendingActions) {
        this.currentNight = currentNight;
        this.pantry = pantry;
        this.rooms = rooms;
        this.pendingActions = pendingActions;
    }

    public Inn(int currentNight, Pantry pantry, Rooms rooms) {
        this.currentNight = currentNight;
        this.pantry = pantry;
        this.rooms = rooms;
        this.pendingActions = new ArrayList<>();
    }

    public Inn() {
        this.currentNight = 0;
        this.pantry = new Pantry();
        this.rooms = new Rooms();
        this.pendingActions = new ArrayList<>();
    }

    public int getCurrentNight() {
        return currentNight;
    }

    public int executeNight() {
        currentNight++;
        ActionContext context = new ActionContext(currentNight, pantry, rooms);
        for (Action action : pendingActions) {
            action.execute(context);
        }
        pendingActions.clear();
        processConsequences();
        return currentNight;
    }

    private void processConsequences() {
        pantry.stockDeliveries(currentNight);
        pantry.discardExpired(currentNight);
    }

    public void addRoom(RoomConfiguration roomConfig) {
        pendingActions.add(roomConfig);
    }

    public void reconfigureRoom(RoomReconfiguration roomReconfig) {
        pendingActions.add(roomReconfig);
    }

    public void processOrder(PlacedOrder order) {
        pendingActions.add(order);
    }

    public List<ProcessedOrder> getOrders() {
        return this.pantry.getOrders();
    }

    public Pantry getPantry() {
        return pantry;
    }

    public Rooms getRooms() {
        return rooms;
    }
}
