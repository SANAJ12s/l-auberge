package ca.ulaval.glo4002.inn.interfaces.rest.mappers;

import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.inn.domain.rooms.settings.RoomPackage;
import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.HomeDimension;
import ca.ulaval.glo4002.inn.domain.travellers.Species;
import ca.ulaval.glo4002.inn.domain.travellers.TravellerInfo;
import ca.ulaval.glo4002.inn.domain.travellers.actions.RequestStayAction;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.request.StayRequest;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StayMapperTest {

    private static final String AN_EXISTENCE_NUMBER = "EX-4417-Q";
    private static final String A_TRAVELLER_NAME = "Aliqua";
    private static final StayRequest A_STAY_REQUEST = new StayRequest(AN_EXISTENCE_NUMBER, A_TRAVELLER_NAME,
            Species.QUIDAM.toString(), 100, HomeDimension.SALARIA.toString(), RoomPackage.COMFORT.toString(), 3);
    private static final RequestStayAction THE_REQUESTED_STAY = new RequestStayAction(
            new TravellerInfo(new ExistenceNumber(AN_EXISTENCE_NUMBER), A_TRAVELLER_NAME, Species.QUIDAM, 100,
                    HomeDimension.SALARIA),
            RoomPackage.COMFORT,
            3);

    private final StayMapper mapper = new StayMapper();

    @Test
    void whenToAction_thenActionCarriesTheRequestedStay() {
        RequestStayAction action = mapper.toAction(A_STAY_REQUEST);

        assertEquals(THE_REQUESTED_STAY, action);
    }
}
