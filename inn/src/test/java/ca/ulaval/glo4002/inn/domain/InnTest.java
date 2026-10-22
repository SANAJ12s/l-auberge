package ca.ulaval.glo4002.inn.domain;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.lastNightSummary.Departures;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.LastNightSummarySnapshotter;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.Servings;
import ca.ulaval.glo4002.inn.domain.nightLog.Facts;
import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.pantry.Pantry;
import ca.ulaval.glo4002.inn.domain.pantry.ProcessedOrder;
import ca.ulaval.glo4002.inn.domain.pantry.Subscription;
import ca.ulaval.glo4002.inn.domain.rooms.Rooms;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.RejectedRooms;
import ca.ulaval.glo4002.inn.domain.travellers.Travellers;
import ca.ulaval.glo4002.inn.interfaces.rest.LastNightSummary;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InnTest {

    private static final int FIRST_NIGHT = 0;
    private static final int A_NIGHT = 67;
    private static final int THE_NEXT_NIGHT = A_NIGHT + 1;
    private static final FoodType A_FOOD_TYPE = FoodType.PLANT;
    private static final int A_QUANTITY = 7;
    private static final int A_DELIVERY_DELAY = 3;
    private static final String A_SUBSCRIPTION_NAME = "Boucherie";
    private static final int A_PERIOD = 4;
    private static final int AN_EXECUTION_NIGHT = 1;
    private static final ProcessedOrder A_PROCESSED_ORDER = new ProcessedOrder(A_FOOD_TYPE, A_QUANTITY,
            A_NIGHT, A_NIGHT + A_DELIVERY_DELAY);
    private static final List<ProcessedOrder> A_PROCESSED_ORDER_LIST = List.of(A_PROCESSED_ORDER, A_PROCESSED_ORDER);
    private static final Subscription A_SUBSCRIPTION = new Subscription(A_SUBSCRIPTION_NAME, A_FOOD_TYPE, A_QUANTITY,
            A_PERIOD, AN_EXECUTION_NIGHT);
    private static final List<Subscription> A_SUBSCRIPTION_LIST = List.of(A_SUBSCRIPTION);
    private static final Rooms ANY_ROOMS = new Rooms();
    private static final RejectedRooms ANY_REJECTED_ROOMS = new RejectedRooms();
    private static final Departures ANY_DEPARTURES = new Departures();
    private static final Servings ANY_SERVINGS = new Servings();
    private static final LastNightSummary A_SUMMARY = new LastNightSummary(FIRST_NIGHT, ANY_SERVINGS, ANY_DEPARTURES);

    private Inn inn;

    @Mock
    private Pantry pantry;
    @Mock
    private Travellers travellers;
    @Mock
    private Action anAction;
    @Mock
    private Action anotherAction;
    @Mock
    private LastNightSummarySnapshotter snapshoter;

    @BeforeEach
    void setUp() {
        inn = new Inn(A_NIGHT, pantry, ANY_ROOMS, ANY_REJECTED_ROOMS, travellers, snapshoter);
    }

    @Test
    void givenNewInn_whenGetNight_thenNightNumber0() {
        Inn newInn = new Inn();

        assertEquals(FIRST_NIGHT, newInn.getCurrentNight());
    }

    @Test
    void whenExecuteNight_thenNightNumberIncrements() {
        Inn innFirstNight = new Inn(FIRST_NIGHT, pantry, ANY_ROOMS, ANY_REJECTED_ROOMS, travellers, snapshoter);

        int night1 = innFirstNight.executeNight();
        int night2 = innFirstNight.executeNight();

        assertEquals(1, night1);
        assertEquals(2, night2);
    }

    @Test
    void whenActionIsAdded_thenActionIsNotExecutedBeforeNight() {
        inn.addPendingAction(anAction);

        verify(anAction, never()).execute(any());
    }

    @Test
    void givenPendingAction_whenExecuteNight_thenActionIsExecutedWithInnContext() {
        inn.addPendingAction(anAction);

        inn.executeNight();

        verify(anAction).execute(new ActionContext(THE_NEXT_NIGHT, pantry, ANY_ROOMS, ANY_REJECTED_ROOMS, travellers));
    }

    @Test
    void givenPendingActions_whenExecuteNight_thenActionsAreExecutedInOrderOfArrival() {
        inn.addPendingAction(anAction);
        inn.addPendingAction(anotherAction);

        inn.executeNight();

        InOrder inOrder = inOrder(anAction, anotherAction);
        inOrder.verify(anAction).execute(any());
        inOrder.verify(anotherAction).execute(any());
    }

    @Test
    void givenPendingAction_whenExecuteNightTwice_thenActionIsExecutedOnce() {
        inn.addPendingAction(anAction);

        inn.executeNight();
        inn.executeNight();

        verify(anAction, times(1)).execute(any());
    }

    @Test
    void givenPendingAction_whenExecuteNight_thenActionIsExecutedBeforeFirstConsequence() {
        inn.addPendingAction(anAction);

        inn.executeNight();

        InOrder inOrder = inOrder(anAction, travellers);
        inOrder.verify(anAction).execute(any());
        inOrder.verify(travellers).welcomeWaitingTravellers(eq(THE_NEXT_NIGHT), eq(ANY_DEPARTURES), any(Facts.class));
    }

    @Test
    void whenExecuteNight_thenConsequencesAreProcessedInOrder() {
        inn.executeNight();

        InOrder inOrder = inOrder(travellers, pantry);
        inOrder.verify(travellers).welcomeWaitingTravellers(eq(THE_NEXT_NIGHT), eq(ANY_DEPARTURES), any(Facts.class));
        inOrder.verify(pantry).stockDeliveries(THE_NEXT_NIGHT);
        inOrder.verify(pantry).discardExpired(THE_NEXT_NIGHT);
        inOrder.verify(travellers).serveOccupants(pantry, THE_NEXT_NIGHT);
        inOrder.verify(travellers)
                .checkoutOccupants(eq(THE_NEXT_NIGHT), eq(ANY_ROOMS), eq(ANY_DEPARTURES), any(Facts.class));
        inOrder.verify(travellers).billOccupants(THE_NEXT_NIGHT);
    }

    @Test
    void whenExecuteNight_thenLastNightLogIsForTheExecutedNight() {
        inn.executeNight();

        assertEquals(THE_NEXT_NIGHT, inn.getLastNightLog().night());
    }

    @Test
    void whenExecuteNight_thenLastNightLogHoldsFactsRecordedByTravellers() {
        inn.executeNight();

        ArgumentCaptor<Facts> recordedFacts = ArgumentCaptor.forClass(Facts.class);
        verify(travellers).checkoutOccupants(eq(THE_NEXT_NIGHT), eq(ANY_ROOMS), eq(ANY_DEPARTURES),
                recordedFacts.capture());
        assertSame(recordedFacts.getValue(), inn.getLastNightLog().facts());
    }

    @Test
    void whenGetOrders_thenDelegateToPantry() {
        inn.getOrders();

        verify(pantry).getOrders();
    }

    @Test
    void whenGetOrders_thenProcessedOrdersAreReturned() {
        when(pantry.getOrders()).thenReturn(A_PROCESSED_ORDER_LIST);

        List<ProcessedOrder> orders = inn.getOrders();

        assertEquals(A_PROCESSED_ORDER_LIST, orders);
    }

    @Test
    void whenGetSubscriptions_thenDelegateToPantry() {
        inn.getSubscriptions();

        verify(pantry).getSubscriptions();
    }

    @Test
    void whenGetSubscriptions_thenSubscriptionsAreReturned() {
        when(pantry.getSubscriptions()).thenReturn(A_SUBSCRIPTION_LIST);

        List<Subscription> subscriptions = inn.getSubscriptions();

        assertEquals(A_SUBSCRIPTION_LIST, subscriptions);
    }

    @Test
    void whenSnapshotLastNightSummary_thenDeligateToLastNightSummarySnapshoter() {
        inn.snapshotLastNightSummary();

        verify(snapshoter).snapshotLastNightSummary(A_NIGHT);
    }

    @Test
    void whenSnapshotLastNightSummary_thenReturnNightSummarySnapshot() {
        when(snapshoter.snapshotLastNightSummary(A_NIGHT)).thenReturn(A_SUMMARY);

        LastNightSummary summary = inn.snapshotLastNightSummary();

        assertEquals(A_SUMMARY, summary);
    }

}
