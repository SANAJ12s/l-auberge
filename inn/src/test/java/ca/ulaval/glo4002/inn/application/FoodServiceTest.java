package ca.ulaval.glo4002.inn.application;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.FrontDesk;
import ca.ulaval.glo4002.inn.domain.Inn;
import ca.ulaval.glo4002.inn.domain.InnRepository;
import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.pantry.actions.CancelSubscriptionAction;
import ca.ulaval.glo4002.inn.domain.pantry.actions.PlaceOrderAction;
import ca.ulaval.glo4002.inn.domain.pantry.actions.SubscribeAction;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FoodServiceTest {

    private static final String A_SUBSCRIPTION_NAME = "Boucherie";
    private static final PlaceOrderAction AN_ORDER_ACTION = new PlaceOrderAction(FoodType.PLANT, 7, 3);
    private static final SubscribeAction A_SUBSCRIPTION_ACTION = new SubscribeAction(A_SUBSCRIPTION_NAME,
            FoodType.PLANT, 5, 4);
    private static final CancelSubscriptionAction A_CANCELLATION = new CancelSubscriptionAction(A_SUBSCRIPTION_NAME);

    @Mock
    private InnRepository repository;
    @Mock
    private Inn inn;
    @Mock
    private FrontDesk frontDesk;
    @InjectMocks
    private FoodService service;

    @BeforeEach
    void setUp() {
        when(repository.getInn()).thenReturn(inn);
        when(inn.getFrontDesk()).thenReturn(frontDesk);
    }

    @Test
    void whenOrderPlaced_thenOrderIsQueuedAsFoodAction() {
        service.processOrder(AN_ORDER_ACTION);

        verify(frontDesk).addFoodAction(AN_ORDER_ACTION);
    }

    @Test
    void whenOrderPlaced_thenInnIsSaved() {
        service.processOrder(AN_ORDER_ACTION);

        verify(repository).save(inn);
    }

    @Test
    void whenSubscriptionCreated_thenSubscriptionIsQueuedAsFoodAction() {
        service.createSubscription(A_SUBSCRIPTION_ACTION);

        verify(frontDesk).addFoodAction(A_SUBSCRIPTION_ACTION);
    }

    @Test
    void whenSubscriptionCreated_thenInnIsSaved() {
        service.createSubscription(A_SUBSCRIPTION_ACTION);

        verify(repository).save(inn);
    }

    @Test
    void whenSubscriptionCancelled_thenCancellationIsQueuedAsFoodAction() {
        service.cancelSubscription(A_CANCELLATION);

        verify(frontDesk).addFoodAction(A_CANCELLATION);
    }

    @Test
    void whenSubscriptionCancelled_thenInnIsSaved() {
        service.cancelSubscription(A_CANCELLATION);

        verify(repository).save(inn);
    }
}
