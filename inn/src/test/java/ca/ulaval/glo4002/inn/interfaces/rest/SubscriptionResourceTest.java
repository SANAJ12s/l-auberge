package ca.ulaval.glo4002.inn.interfaces.rest;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.application.InnService;
import jakarta.ws.rs.core.Response;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class SubscriptionResourceTest {

    private static final String A_SUBSCRIPTION_NAME = "Boucherie";

    @Mock
    private InnService service;

    @InjectMocks
    private SubscriptionResource resource;

    @Test
    void whenCancelSubscription_thenInnCancelsSubscription() {
        resource.cancelSubscription(A_SUBSCRIPTION_NAME);

        verify(service).cancelSubscription(A_SUBSCRIPTION_NAME);
    }

    @Test
    void whenCancelSubscription_thenReturnsAcceptedStatus() {
        Response response = resource.cancelSubscription(A_SUBSCRIPTION_NAME);

        assertEquals(Response.Status.ACCEPTED.getStatusCode(), response.getStatus());
    }
}
