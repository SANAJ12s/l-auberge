package ca.ulaval.glo4002.inn.interfaces.rest;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.application.InnService;
import ca.ulaval.glo4002.inn.application.PresentTravellers;
import ca.ulaval.glo4002.inn.domain.species.Metamorph;
import ca.ulaval.glo4002.inn.domain.species.Species;
import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.HomeDimension;
import ca.ulaval.glo4002.inn.domain.travellers.Traveller;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.InnStateResponse;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.travellers.PresentTravellerResponse;
import ca.ulaval.glo4002.inn.interfaces.rest.mappers.TravellerMapper;
import jakarta.ws.rs.core.Response;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InnResourceTest {

    private static final int A_NIGHT = 5;
    private static final String AN_EXISTENCE_NUMBER = "EX-4417-Q";
    private static final String A_TRAVELLER_NAME = "Aliqua";
    private static final List<PresentTravellerResponse> PRESENT_TRAVELLER_RESPONSES = List.of(
            new PresentTravellerResponse(AN_EXISTENCE_NUMBER, A_TRAVELLER_NAME, "QUIDAM", 1, true, null, null));
    private static final Map<Traveller, Metamorph> PRESENT_METAMORPHS = Map.of();

    @Mock
    private InnService service;
    @Mock
    private TravellerMapper travellerMapper;
    @Mock
    private Species species;
    @InjectMocks
    private InnResource resource;
    private List<Traveller> travellers;

    @BeforeEach
    void setUp() {
        travellers = List.of(new Traveller(
                new ExistenceNumber(AN_EXISTENCE_NUMBER), A_TRAVELLER_NAME, species, 100, HomeDimension.SALARIA));
    }

    @Test
    void whenGetInnState_thenReturnsCurrentNight() {
        when(service.getInnState()).thenReturn(A_NIGHT);

        Response response = resource.getInnState();

        assertEquals(A_NIGHT, ((InnStateResponse) response.getEntity()).currentNight);
    }

    @Test
    void whenGetInnState_thenReturnsOkStatus() {
        Response response = resource.getInnState();

        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
    }

    @Test
    void whenGetPresentTravellers_thenReturnsMappedPresentTravellers() {
        when(service.getPresentTravellers()).thenReturn(new PresentTravellers(travellers, PRESENT_METAMORPHS));
        when(travellerMapper.toPresentResponse(travellers, PRESENT_METAMORPHS))
                .thenReturn(PRESENT_TRAVELLER_RESPONSES);

        Response response = resource.getPresentTravellers();

        assertEquals(PRESENT_TRAVELLER_RESPONSES, response.getEntity());
    }

    @Test
    void whenGetPresentTravellers_thenReturnsOkStatus() {
        when(service.getPresentTravellers()).thenReturn(new PresentTravellers(travellers, PRESENT_METAMORPHS));

        Response response = resource.getPresentTravellers();

        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
    }
}
