package ca.ulaval.glo4002.inn.domain;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Stream;

public class FrontDesk {

    private final List<Action> foodActions;
    private final List<Action> roomActions;
    private final List<Action> employmentActions;
    private final List<Action> amenityActions;

    public FrontDesk() {
        foodActions = new ArrayList<>();
        roomActions = new ArrayList<>();
        employmentActions = new ArrayList<>();
        amenityActions = new ArrayList<>();
    }

    public FrontDesk(List<Action> foodActions, List<Action> roomActions, List<Action> employmentActions,
            List<Action> amenityActions) {
        this.foodActions = new ArrayList<>(foodActions);
        this.roomActions = new ArrayList<>(roomActions);
        this.employmentActions = new ArrayList<>(employmentActions);
        this.amenityActions = new ArrayList<>(amenityActions);
    }

    public FrontDesk copy() {
        return new FrontDesk(foodActions, roomActions, employmentActions, amenityActions);
    }

    public List<Action> getFoodActions() {
        return List.copyOf(foodActions);
    }

    public List<Action> getRoomActions() {
        return List.copyOf(roomActions);
    }

    public List<Action> getEmploymentActions() {
        return List.copyOf(employmentActions);
    }

    public List<Action> getAmenityActions() {
        return List.copyOf(amenityActions);
    }

    public List<Action> actionsToExecute() {
        List<Action> actionsToExecute = Stream.of(foodActions, roomActions, employmentActions, amenityActions)
                .flatMap(Collection::stream)
                .toList();

        clearActions();

        return actionsToExecute;
    }

    public void addFoodAction(Action foodAction) {
        foodActions.add(foodAction);
    }

    public void addRoomAction(Action roomAction) {
        roomActions.add(roomAction);
    }

    public void addEmploymentAction(Action employmentAction) {
        employmentActions.add(employmentAction);
    }

    public void addAmenityAction(Action amenityAction) {
        amenityActions.add(amenityAction);
    }

    private void clearActions() {
        foodActions.clear();
        roomActions.clear();
        employmentActions.clear();
        amenityActions.clear();
    }
}
