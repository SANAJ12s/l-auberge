package ca.ulaval.glo4002.inn.domain;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Stream;

public class FrontDesk {

    private List<Action> foodActions;
    private List<Action> roomActions;
    private List<Action> employmentActions;

    public FrontDesk() {
        foodActions = new ArrayList<>();
        roomActions = new ArrayList<>();
        employmentActions = new ArrayList<>();
    }

    public List<Action> actionsToExecute() {
        List<Action> actionsToExecute = Stream.of(foodActions, roomActions, employmentActions)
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

    private void clearActions() {
        foodActions.clear();
        roomActions.clear();
        employmentActions.clear();
    }
}
