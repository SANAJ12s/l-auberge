package ca.ulaval.glo4002.inn.interfaces.rest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.application.InnService;
import ca.ulaval.glo4002.inn.domain.species.Species;
import ca.ulaval.glo4002.inn.domain.travellers.*;
import ca.ulaval.glo4002.inn.domain.travellers.exceptions.TravellerNotFoundException;
import ca.ulaval.glo4002.inn.interfaces.rest.mappers.TravellerMapper;
import jakarta.ws.rs.core.Response;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TravellerResourceTest {

    private static final String AN_EXISTANCE_STRING_NUMBER = "EX-4417-Q";
    private static final int A_NUMBER = 67;
    private static final ExistenceNumber AN_EXISTANCE_NUMBER = new ExistenceNumber(AN_EXISTANCE_STRING_NUMBER);
    private static final String A_TRAVELLER_NAME = "Aliqua";
    private static final int A_MASS = A_NUMBER;
    private static final HomeDimension A_HOME_DIMENSION = HomeDimension.BOUCANIA;

    @Mock
    private InnService innService;
    @Mock
    private TravellerMapper travellerMapper;
    @Mock
    private Species species;

    @InjectMocks
    private TravellerResource travellerResource;
    private Traveller aTraveller;

    @BeforeEach
    void setUp() {
        aTraveller = new Traveller(AN_EXISTANCE_NUMBER, A_TRAVELLER_NAME, species, A_MASS, A_HOME_DIMENSION);
    }

    @Test
    void whenGetTravellerInformation_thenDelegateToInn() {
        travellerResource.getTravellerInformations(AN_EXISTANCE_STRING_NUMBER);

        verify(innService).getTraveller(AN_EXISTANCE_STRING_NUMBER);
    }

    @Test
    void givenExistingTraveller_whenGetTravellerInformation_thenReturnOKStatusResponse() {
        when(innService.getTraveller(AN_EXISTANCE_STRING_NUMBER)).thenReturn(aTraveller);

        Response response = travellerResource.getTravellerInformations(AN_EXISTANCE_STRING_NUMBER);

        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
    }

    @Test
    void givenNonexistingTraveller_whenGetTravellerInformation_thenThrowsException() {
        when(innService.getTraveller(AN_EXISTANCE_STRING_NUMBER)).thenThrow(TravellerNotFoundException.class);

        Executable getTravellerInformation = () -> travellerResource
                .getTravellerInformations(AN_EXISTANCE_STRING_NUMBER);

        assertThrows(TravellerNotFoundException.class, getTravellerInformation);
    }
}
