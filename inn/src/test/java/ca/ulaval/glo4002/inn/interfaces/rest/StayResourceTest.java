package ca.ulaval.glo4002.inn.interfaces.rest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.application.InnService;
import ca.ulaval.glo4002.inn.domain.rooms.settings.RoomPackage;
import ca.ulaval.glo4002.inn.domain.travellers.*;
import ca.ulaval.glo4002.inn.domain.travellers.actions.StayConfiguration;
import ca.ulaval.glo4002.inn.domain.travellers.actions.TravellerConfiguration;
import ca.ulaval.glo4002.inn.domain.travellers.stays.Stay;
import ca.ulaval.glo4002.inn.domain.travellers.stays.StayDuration;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.request.StayRequest;
import ca.ulaval.glo4002.inn.interfaces.rest.mappers.StayMapper;
import ca.ulaval.glo4002.inn.interfaces.rest.mappers.TravellerMapper;
import jakarta.ws.rs.core.Response;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StayResourceTest {

    private static final String AN_EXISTANCE_NUMBER = "EX-4417-Q";
    private static final String A_TRAVELLER_NAME = "Aliqua";
    private static final String A_SPECIES = "QUIDAM";
    private static final int A_MASS = 100;
    private static final String A_HOME_DIMENSION = "SALARIA";
    private static final String A_ROOM_PACKAGE = "COMFORT";
    private static final int A_NUMBER_OF_NIGHTS = 3;

    private static final Response ACCEPTED_RESPONSE = Response.accepted().build();

    private static final StayRequest A_STAY_REQUEST = new StayRequest(
            AN_EXISTANCE_NUMBER, A_TRAVELLER_NAME, A_SPECIES, A_MASS, A_HOME_DIMENSION, A_ROOM_PACKAGE,
            A_NUMBER_OF_NIGHTS);

    private static final Traveller A_TRAVELLER = new Traveller(
            new ExistanceNumber(AN_EXISTANCE_NUMBER),
            new TravellerName(A_TRAVELLER_NAME),
            Species.fromString(A_SPECIES),
            new TravellerMassKg(A_MASS),
            HomeDimension.fromString(A_HOME_DIMENSION));

    private static final Stay A_STAY = new Stay(
            RoomPackage.fromString(A_ROOM_PACKAGE),
            new StayDuration(A_NUMBER_OF_NIGHTS));

    private static final StayConfiguration A_STAY_CONFIGURATION = new StayConfiguration(A_TRAVELLER, A_STAY);
    private static final TravellerConfiguration A_TRAVELLER_CONFIGURATION = new TravellerConfiguration(A_TRAVELLER,
            A_STAY);

    @Mock
    private InnService innService;
    @Mock
    private StayMapper stayMapper;
    @Mock
    private TravellerMapper travellerMapper;

    @InjectMocks
    private StayResource stayResource;

    @BeforeEach
    void setUp() {
        when(stayMapper.toDomain(A_STAY_REQUEST)).thenReturn(A_STAY);
        when(stayMapper.toAction(A_TRAVELLER, A_STAY)).thenReturn(A_STAY_CONFIGURATION);

        when(travellerMapper.toDomain(A_STAY_REQUEST)).thenReturn(A_TRAVELLER);
        when(travellerMapper.toAction(A_TRAVELLER, A_STAY)).thenReturn(A_TRAVELLER_CONFIGURATION);
    }

    @Test
    void whenBookStay_thenDelegatesStayConfigToInnService() {
        stayResource.bookStay(A_STAY_REQUEST);

        verify(innService).configureStay(A_STAY_CONFIGURATION);
    }

    @Test
    void whenBookStay_thenDelegatesTravellerConfigToInnService() {
        stayResource.bookStay(A_STAY_REQUEST);

        verify(innService).addTraveller(A_TRAVELLER_CONFIGURATION);
    }

    @Test
    void whenBookStay_thenReturnsAcceptedResponse() {
        Response response = stayResource.bookStay(A_STAY_REQUEST);

        assertEquals(ACCEPTED_RESPONSE.getStatus(), response.getStatus());
    }
}
