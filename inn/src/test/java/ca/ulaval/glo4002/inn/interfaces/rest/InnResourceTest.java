package ca.ulaval.glo4002.inn.interfaces.rest;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.application.InnService;
import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.HomeDimension;
import ca.ulaval.glo4002.inn.domain.travellers.Species;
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
    private static final List<Traveller> PRESENT_TRAVELLERS = List.of(new Traveller(
            new ExistenceNumber(AN_EXISTENCE_NUMBER), A_TRAVELLER_NAME, Species.QUIDAM, 100, HomeDimension.SALARIA));
    private static final List<PresentTravellerResponse> PRESENT_TRAVELLER_RESPONSES = List.of(
            new PresentTravellerResponse(AN_EXISTENCE_NUMBER, A_TRAVELLER_NAME, Species.QUIDAM.toString(), 1, true));

    @Mock
    private InnService service;
    @Mock
    private TravellerMapper travellerMapper;
    @InjectMocks
    private InnResource resource;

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
        when(service.getPresentTravellers()).thenReturn(PRESENT_TRAVELLERS);
        when(travellerMapper.toPresentResponse(PRESENT_TRAVELLERS)).thenReturn(PRESENT_TRAVELLER_RESPONSES);

        Response response = resource.getPresentTravellers();

        assertEquals(PRESENT_TRAVELLER_RESPONSES, response.getEntity());
    }

    @Test
    void whenGetPresentTravellers_thenReturnsOkStatus() {
        Response response = resource.getPresentTravellers();

        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
    }
}
