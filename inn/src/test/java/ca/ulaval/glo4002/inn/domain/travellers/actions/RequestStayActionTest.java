package ca.ulaval.glo4002.inn.domain.travellers.actions;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.Inn;
import ca.ulaval.glo4002.inn.domain.species.Species;
import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.HomeDimension;
import ca.ulaval.glo4002.inn.domain.travellers.TravellerInfo;
import ca.ulaval.glo4002.inn.domain.travellers.stays.RoomPackage;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class RequestStayActionTest {

    private static final RoomPackage A_ROOM_PACKAGE = RoomPackage.COMFORT;
    private static final int A_NUMBER_OF_NIGHTS = 3;
    private static final boolean PRIVATE_ROOM = true;

    @Mock
    private Species species;
    @Mock
    private Inn inn;
    private TravellerInfo travellerInfo;

    @BeforeEach
    void setUp() {
        travellerInfo = new TravellerInfo(new ExistenceNumber("EX-01"), "Bob", species, 100, HomeDimension.BOUCANIA);
    }

    @Test
    void givenPrivateRoomRequested_whenExecuted_thenInnBooksWithPrivateRoomPreference() {
        RequestStayAction action = new RequestStayAction(travellerInfo, A_ROOM_PACKAGE, A_NUMBER_OF_NIGHTS,
                PRIVATE_ROOM);

        action.execute(inn);

        verify(inn).requestAStay(travellerInfo, A_ROOM_PACKAGE, A_NUMBER_OF_NIGHTS, PRIVATE_ROOM);
    }
}
