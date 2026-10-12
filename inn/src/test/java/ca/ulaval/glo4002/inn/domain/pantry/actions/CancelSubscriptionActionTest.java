package ca.ulaval.glo4002.inn.domain.pantry.actions;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.ActionContext;
import ca.ulaval.glo4002.inn.domain.pantry.Pantry;
import ca.ulaval.glo4002.inn.domain.rooms.Rooms;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.RejectedRooms;
import ca.ulaval.glo4002.inn.domain.travellers.Travellers;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class CancelSubscriptionActionTest {

    private static final String A_SUBSCRIPTION_NAME = "Boucherie";
    private static final int AN_EXECUTION_NIGHT = 5;

    @Mock
    private Pantry pantry;

    @Test
    void whenExecuted_thenPantryCancelsSubscriptionByName() {
        CancelSubscriptionAction action = new CancelSubscriptionAction(A_SUBSCRIPTION_NAME);

        action.execute(
                new ActionContext(AN_EXECUTION_NIGHT, pantry, new Rooms(), new RejectedRooms(), new Travellers()));

        verify(pantry).cancelSubscription(A_SUBSCRIPTION_NAME);
    }
}
