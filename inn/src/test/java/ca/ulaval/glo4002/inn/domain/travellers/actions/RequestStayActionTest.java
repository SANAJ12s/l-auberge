package ca.ulaval.glo4002.inn.domain.travellers.actions;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.Inn;
import ca.ulaval.glo4002.inn.domain.rooms.settings.RoomPackage;
import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.HomeDimension;
import ca.ulaval.glo4002.inn.domain.travellers.Species;
import ca.ulaval.glo4002.inn.domain.travellers.TravellerInfo;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class RequestStayActionTest {

    private static final RoomPackage A_ROOM_PACKAGE = RoomPackage.COMFORT;
    private static final int A_NUMBER_OF_NIGHTS = 3;
    private static final TravellerInfo TRAVELLER_INFO = new TravellerInfo(new ExistenceNumber("EX-01"), "Bob",
            Species.MERFOLK, 100, HomeDimension.BOUCANIA);

    @Mock
    private Inn inn;

    @Test
    void whenExecuted_thenInnDemandsStay() {
        RequestStayAction action = new RequestStayAction(TRAVELLER_INFO, A_ROOM_PACKAGE, A_NUMBER_OF_NIGHTS);

        action.execute(inn);

        verify(inn).requestAStay(TRAVELLER_INFO, A_ROOM_PACKAGE, A_NUMBER_OF_NIGHTS);
    }
}
