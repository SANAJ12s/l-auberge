package ca.ulaval.glo4002.inn.interfaces.rest.mappers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.inn.domain.rooms.settings.RoomPackage;
import ca.ulaval.glo4002.inn.domain.travellers.ExistanceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.HomeDimension;
import ca.ulaval.glo4002.inn.domain.travellers.Species;
import ca.ulaval.glo4002.inn.domain.travellers.Traveller;
import ca.ulaval.glo4002.inn.domain.travellers.TravellerMassKg;
import ca.ulaval.glo4002.inn.domain.travellers.TravellerName;
import ca.ulaval.glo4002.inn.domain.travellers.actions.DemandStayAction;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.request.StayRequest;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StayMapperTest {

    private static final String AN_EXISTENCE_NUMBER = "EX-4417-Q";
    private static final String A_TRAVELLER_NAME = "Aliqua";
    private static final int A_MASS_KG = 100;
    private static final int A_NUMBER_OF_NIGHTS = 3;
    private static final StayRequest A_STAY_REQUEST = new StayRequest(AN_EXISTENCE_NUMBER, A_TRAVELLER_NAME, "QUIDAM",
            A_MASS_KG, "SALARIA", "COMFORT", A_NUMBER_OF_NIGHTS);

    private StayMapper stayMapper;

    @BeforeEach
    void setUp() {
        stayMapper = new StayMapper();
    }

    @Test
    void whenToAction_thenActionIsMappedFromRequest() {
        DemandStayAction action = stayMapper.toAction(A_STAY_REQUEST);

        Traveller traveller = action.traveller();
        assertEquals(new ExistanceNumber(AN_EXISTENCE_NUMBER), traveller.getExistanceNumber());
        assertEquals(new TravellerName(A_TRAVELLER_NAME), traveller.getTravellerName());
        assertEquals(Species.QUIDAM, traveller.getSpecies());
        assertEquals(new TravellerMassKg(A_MASS_KG), traveller.getTravellerMassKg());
        assertEquals(HomeDimension.SALARIA, traveller.getHomeDimension());
        assertEquals(RoomPackage.COMFORT, action.roomPackage());
        assertEquals(A_NUMBER_OF_NIGHTS, action.nights());
    }
}
