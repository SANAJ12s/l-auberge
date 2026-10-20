package ca.ulaval.glo4002.inn.interfaces.rest;

import java.util.List;

import ca.ulaval.glo4002.inn.application.FoodService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.application.InnService;
import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.pantry.Subscription;
import ca.ulaval.glo4002.inn.domain.pantry.SubscriptionStatus;
import ca.ulaval.glo4002.inn.domain.pantry.actions.CancelSubscriptionAction;
import ca.ulaval.glo4002.inn.domain.pantry.actions.SubscribeAction;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.request.SubscriptionRequest;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.pantry.SubscriptionResponse;
import ca.ulaval.glo4002.inn.interfaces.rest.mappers.SubscriptionMapper;
import jakarta.ws.rs.core.Response;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SubscriptionResourceTest {

    private static final String A_SUBSCRIPTION_NAME = "Boucherie";
    private static final FoodType A_FOOD_TYPE = FoodType.MEAT;
    private static final int A_QUANTITY = 10;
    private static final int A_PERIOD = 4;
    private static final int AN_EXECUTION_NIGHT = 1;
    private static final int A_NEXT_DELIVERY_NIGHT = 5;
    private static final Subscription A_SUBSCRIPTION = new Subscription(A_SUBSCRIPTION_NAME, A_FOOD_TYPE, A_QUANTITY,
            A_PERIOD, AN_EXECUTION_NIGHT);
    private static final List<Subscription> A_SUBSCRIPTION_LIST = List.of(A_SUBSCRIPTION);
    private static final SubscriptionResponse A_SUBSCRIPTION_RESPONSE = new SubscriptionResponse(A_SUBSCRIPTION_NAME,
            A_FOOD_TYPE.toString(), A_QUANTITY, A_PERIOD, SubscriptionStatus.ACTIVE.toString(), null,
            A_NEXT_DELIVERY_NIGHT);
    private static final List<SubscriptionResponse> A_SUBSCRIPTION_RESPONSE_LIST = List.of(A_SUBSCRIPTION_RESPONSE);
    private static final SubscriptionRequest A_SUBSCRIPTION_REQUEST = new SubscriptionRequest(A_SUBSCRIPTION_NAME,
            A_FOOD_TYPE.toString(), A_QUANTITY, A_PERIOD);
    private static final SubscribeAction A_SUBSCRIPTION_ACTION = new SubscribeAction(A_SUBSCRIPTION_NAME,
            A_FOOD_TYPE, A_QUANTITY, A_PERIOD);
    private static final CancelSubscriptionAction A_CANCELLATION = new CancelSubscriptionAction(A_SUBSCRIPTION_NAME);

    @Mock
    private InnService service;
    @Mock
    private FoodService foodService;
    @Mock
    private SubscriptionMapper mapper;

    @InjectMocks
    private SubscriptionResource resource;

    @Test
    void whenGetSubscriptions_thenReturnsOkStatus() {
        Response response = resource.getSubscriptions();

        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
    }

    @Test
    void whenGetSubscriptions_thenReturnsListOfSubscriptions() {
        when(service.getSubscriptions()).thenReturn(A_SUBSCRIPTION_LIST);
        when(mapper.toResponse(A_SUBSCRIPTION_LIST)).thenReturn(A_SUBSCRIPTION_RESPONSE_LIST);

        Response response = resource.getSubscriptions();

        assertEquals(A_SUBSCRIPTION_RESPONSE_LIST, response.getEntity());
    }

    @Test
    void givenNoSubscriptions_whenGetSubscriptions_thenReturnsEmptyList() {
        List<Subscription> emptySubscriptions = List.of();
        List<SubscriptionResponse> emptyResponse = List.of();
        when(service.getSubscriptions()).thenReturn(emptySubscriptions);
        when(mapper.toResponse(emptySubscriptions)).thenReturn(emptyResponse);

        Response response = resource.getSubscriptions();

        assertEquals(emptyResponse, response.getEntity());
    }

    @Test
    void whenSubscribe_thenServiceCreatesTheMappedSubscription() {
        when(mapper.toAction(A_SUBSCRIPTION_REQUEST)).thenReturn(A_SUBSCRIPTION_ACTION);

        resource.subscribe(A_SUBSCRIPTION_REQUEST);

        verify(foodService).createSubscription(A_SUBSCRIPTION_ACTION);
    }

    @Test
    void whenSubscribe_thenReturnsAcceptedStatus() {
        Response response = resource.subscribe(A_SUBSCRIPTION_REQUEST);

        assertEquals(Response.Status.ACCEPTED.getStatusCode(), response.getStatus());
    }

    @Test
    void whenCancelSubscription_thenServiceCancelsTheMappedSubscription() {
        when(mapper.toAction(A_SUBSCRIPTION_NAME)).thenReturn(A_CANCELLATION);

        resource.cancelSubscription(A_SUBSCRIPTION_NAME);

        verify(foodService).cancelSubscription(A_CANCELLATION);
    }

    @Test
    void whenCancelSubscription_thenReturnsAcceptedStatus() {
        Response response = resource.cancelSubscription(A_SUBSCRIPTION_NAME);

        assertEquals(Response.Status.ACCEPTED.getStatusCode(), response.getStatus());
    }
}
