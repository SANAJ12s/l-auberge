package ca.ulaval.glo4002.inn.interfaces.rest.mappers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import ca.ulaval.glo4002.inn.domain.rooms.settings.RoomPackage;
import ca.ulaval.glo4002.inn.domain.species.Species;
import ca.ulaval.glo4002.inn.domain.species.SpeciesFactory;
import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.HomeDimension;
import ca.ulaval.glo4002.inn.domain.travellers.TravellerInfo;
import ca.ulaval.glo4002.inn.domain.travellers.actions.RequestStayAction;
import ca.ulaval.glo4002.inn.interfaces.configuration.CustomJsonProvider;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.request.StayRequest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StayMapperTest {

    private static final String AN_EXISTENCE_NUMBER = "EX-4417-Q";
    private static final String A_TRAVELLER_NAME = "Aliqua";
    private static final String A_SPECIES_NAME = "QUIDAM";
    private static final StayRequest A_STAY_REQUEST = new StayRequest(AN_EXISTENCE_NUMBER, A_TRAVELLER_NAME,
            A_SPECIES_NAME, 100, HomeDimension.SALARIA.toString(), RoomPackage.COMFORT.toString(), 3, false);

    @Mock
    private SpeciesFactory speciesFactory;
    @Mock
    private Species species;
    @InjectMocks
    private StayMapper mapper;

    private final ObjectMapper json = new CustomJsonProvider().getContext(StayRequest.class);

    @BeforeEach
    void setUp() {
        when(speciesFactory.createSpecies(A_SPECIES_NAME)).thenReturn(species);
    }

    @Test
    void whenToAction_thenActionCarriesTheRequestedStay() {
        RequestStayAction theRequestedStay = new RequestStayAction(
                new TravellerInfo(new ExistenceNumber(AN_EXISTENCE_NUMBER), A_TRAVELLER_NAME, species, 100,
                        HomeDimension.SALARIA),
                RoomPackage.COMFORT,
                3);

        RequestStayAction action = mapper.toAction(A_STAY_REQUEST);

        assertEquals(theRequestedStay, action);
    }

    @Test
    void givenPrivateRoomTrueInJson_whenMappingRequest_thenActionRequestsPrivateRoom()
            throws JsonProcessingException {
        ObjectNode payload = json.valueToTree(A_STAY_REQUEST);
        payload.put("privateRoom", true);

        RequestStayAction action = mapper.toAction(json.treeToValue(payload, StayRequest.class));

        assertTrue(action.privateRoom());
    }

    @Test
    void givenPrivateRoomOmittedInJson_whenMappingRequest_thenActionRequestsSharedRoom()
            throws JsonProcessingException {
        ObjectNode payload = json.valueToTree(A_STAY_REQUEST);
        payload.remove("privateRoom");

        RequestStayAction action = mapper.toAction(json.treeToValue(payload, StayRequest.class));

        assertFalse(action.privateRoom());
    }
}
