
package ca.ulaval.glo4002.inn.domain;

import java.util.List;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FrontDeskTest {

    private static final Action A_FOOD_ACTION = inn -> {
    };
    private static final Action A_ROOM_ACTION = inn -> {
    };
    private static final Action AN_EMPLOYMENT_ACTION = inn -> {
    };
    private static final Action AN_AMENITY_ACTION = inn -> {
    };

    @Test
    void whenCreatingFrontDesk_thenActionsAreEmpty() {
        FrontDesk frontDesk = new FrontDesk();

        assertTrue(frontDesk.actionsToExecute().isEmpty());
    }

    @Test
    void whenCreatingFrontDeskWithActions_thenActionsAreInitialized() {
        FrontDesk frontDesk = new FrontDesk(
                List.of(A_FOOD_ACTION),
                List.of(A_ROOM_ACTION),
                List.of(AN_EMPLOYMENT_ACTION),
                List.of(AN_AMENITY_ACTION));

        List<Action> actions = frontDesk.actionsToExecute();

        assertEquals(4, actions.size());
        assertEquals(A_FOOD_ACTION, actions.get(0));
        assertEquals(A_ROOM_ACTION, actions.get(1));
        assertEquals(AN_EMPLOYMENT_ACTION, actions.get(2));
        assertEquals(AN_AMENITY_ACTION, actions.get(3));
    }

    @Test
    void whenAddingFoodAction_thenActionIsAdded() {
        FrontDesk frontDesk = new FrontDesk();

        frontDesk.addFoodAction(A_FOOD_ACTION);

        assertEquals(List.of(A_FOOD_ACTION), frontDesk.actionsToExecute());
    }

    @Test
    void whenAddingRoomAction_thenActionIsAdded() {
        FrontDesk frontDesk = new FrontDesk();

        frontDesk.addRoomAction(A_ROOM_ACTION);

        assertEquals(List.of(A_ROOM_ACTION), frontDesk.actionsToExecute());
    }

    @Test
    void whenAddingEmploymentAction_thenActionIsAdded() {
        FrontDesk frontDesk = new FrontDesk();

        frontDesk.addEmploymentAction(AN_EMPLOYMENT_ACTION);

        assertEquals(List.of(AN_EMPLOYMENT_ACTION), frontDesk.actionsToExecute());
    }

    @Test
    void whenExecutingActions_thenActionsAreReturnedInCategoryOrder() {
        FrontDesk frontDesk = new FrontDesk();

        frontDesk.addEmploymentAction(AN_EMPLOYMENT_ACTION);
        frontDesk.addRoomAction(A_ROOM_ACTION);
        frontDesk.addFoodAction(A_FOOD_ACTION);

        List<Action> actions = frontDesk.actionsToExecute();

        assertEquals(List.of(
                A_FOOD_ACTION,
                A_ROOM_ACTION,
                AN_EMPLOYMENT_ACTION), actions);
    }

    @Test
    void givenAmenityAndEmploymentActions_whenActionsToExecute_thenAmenityActionsComeLast() {
        FrontDesk frontDesk = new FrontDesk();
        frontDesk.addAmenityAction(AN_AMENITY_ACTION);
        frontDesk.addEmploymentAction(AN_EMPLOYMENT_ACTION);

        List<Action> actions = frontDesk.actionsToExecute();

        assertEquals(List.of(AN_EMPLOYMENT_ACTION, AN_AMENITY_ACTION), actions);
    }

    @Test
    void whenExecutingActions_thenActionsAreCleared() {
        FrontDesk frontDesk = new FrontDesk();

        frontDesk.addFoodAction(A_FOOD_ACTION);
        frontDesk.addRoomAction(A_ROOM_ACTION);
        frontDesk.addEmploymentAction(AN_EMPLOYMENT_ACTION);

        frontDesk.actionsToExecute();

        assertTrue(frontDesk.actionsToExecute().isEmpty());
    }

    @Test
    void givenACopy_whenAddingAnActionToTheCopy_thenTheOriginalHasNoAction() {
        FrontDesk frontDesk = new FrontDesk();
        FrontDesk copy = frontDesk.copy();

        copy.addFoodAction(A_FOOD_ACTION);

        assertTrue(frontDesk.getFoodActions().isEmpty());
    }
}
