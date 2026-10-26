package ca.ulaval.glo4002.inn.domain.travellers.actions;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.Inn;
import ca.ulaval.glo4002.inn.domain.rooms.settings.RoomPackage;
import ca.ulaval.glo4002.inn.domain.travellers.Traveller;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class DemandStayActionTest {

    private static final RoomPackage A_ROOM_PACKAGE = RoomPackage.COMFORT;
    private static final int A_NUMBER_OF_NIGHTS = 3;

    @Mock
    private Inn inn;
    @Mock
    private Traveller traveller;

    @Test
    void whenExecuted_thenInnDemandsStay() {
        DemandStayAction action = new DemandStayAction(traveller, A_ROOM_PACKAGE, A_NUMBER_OF_NIGHTS);

        action.execute(inn);

        verify(inn).demandStay(traveller, A_ROOM_PACKAGE, A_NUMBER_OF_NIGHTS);
    }
}
