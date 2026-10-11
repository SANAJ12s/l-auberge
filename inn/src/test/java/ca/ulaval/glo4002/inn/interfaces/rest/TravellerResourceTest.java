package ca.ulaval.glo4002.inn.interfaces.rest;

import ca.ulaval.glo4002.inn.application.InnService;
import ca.ulaval.glo4002.inn.domain.travellers.*;
import ca.ulaval.glo4002.inn.domain.travellers.exceptions.TravellerNotFoundException;
import ca.ulaval.glo4002.inn.interfaces.rest.mappers.StayMapper;
import ca.ulaval.glo4002.inn.interfaces.rest.mappers.TravellerMapper;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TravellerResourceTest {
    private static final String AN_EXISTANCE_STRING_NUMBER = "EX-4417-Q";
    private static final int A_NUMBER = 67;
    private static final ExistanceNumber AN_EXISTANCE_NUMBER = new ExistanceNumber("EX-4417-Q");
    private static final TravellerName A_TRAVELLER_NAME = new TravellerName("Aliqua");
    private static final Species A_SPECIES = Species.ONDIN;
    private static final TravellerMassKg A_MASS = new TravellerMassKg(A_NUMBER);
    private static final HomeDimension A_HOME_DIMENSION = HomeDimension.BOUCANIA;
    private static final Traveller A_TRAVELLER = new Traveller(AN_EXISTANCE_NUMBER, A_TRAVELLER_NAME, A_SPECIES, A_MASS,
            A_HOME_DIMENSION);
    private static final Response OK_RESPONSE = Response.ok().build();
    private static final Response NOT_FOUND_RESPONSE = Response.status(Response.Status.NOT_FOUND).build();

    @Mock
    private InnService innService;
    @Mock
    private TravellerMapper travellerMapper;
    @Mock
    private StayMapper stayMapper;

    @InjectMocks
    private TravellerResource travellerResource;

    @Test
    void whenGetTravellerInformation_thenDelegateToInn() {
        travellerResource.getTravellerInformations(AN_EXISTANCE_STRING_NUMBER);

        verify(innService).getTraveller(AN_EXISTANCE_STRING_NUMBER);
    }

    @Test
    void GivenExistingTraveller_whenGetTravellerInformation_thenReturnOKStatusResponse() {
        when(innService.getTraveller(AN_EXISTANCE_STRING_NUMBER)).thenReturn(A_TRAVELLER);

        Response response = travellerResource.getTravellerInformations(AN_EXISTANCE_STRING_NUMBER);

        assertEquals(OK_RESPONSE.getStatus(), response.getStatus());
    }

    @Test
    void GivenNonexistingTraveller_whenGetTravellerInformation_thenThrowsException() {
        when(innService.getTraveller(AN_EXISTANCE_STRING_NUMBER)).thenThrow(TravellerNotFoundException.class);

        Executable getTravellerInformation = () -> travellerResource.getTravellerInformations(AN_EXISTANCE_STRING_NUMBER);

        assertThrows(TravellerNotFoundException.class, getTravellerInformation);
    }

    @Test
    void GivenNonexistingTraveller_whenGetTravellerInformation_thenReturnOKStatusResponse() throws TravellerNotFoundException {
        when(innService.getTraveller(AN_EXISTANCE_STRING_NUMBER)).thenThrow(TravellerNotFoundException.class);

        Response response = travellerResource.getTravellerInformations(AN_EXISTANCE_STRING_NUMBER);
        assertEquals(NOT_FOUND_RESPONSE.getStatus(), response.getStatus());

    }
}