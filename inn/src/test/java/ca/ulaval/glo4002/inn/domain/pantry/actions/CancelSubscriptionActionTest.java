package ca.ulaval.glo4002.inn.domain.pantry.actions;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.Inn;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class CancelSubscriptionActionTest {

    private static final String A_SUBSCRIPTION_NAME = "Boucherie";

    @Mock
    private Inn inn;

    @Test
    void whenExecuted_thenInnCancelsSubscriptionByName() {
        CancelSubscriptionAction action = new CancelSubscriptionAction(A_SUBSCRIPTION_NAME);

        action.execute(inn);

        verify(inn).cancelSubscription(A_SUBSCRIPTION_NAME);
    }
}
