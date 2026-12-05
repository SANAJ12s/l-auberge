package ca.ulaval.glo4002.inn.interfaces.rest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.application.InnService;
import ca.ulaval.glo4002.inn.application.RoomService;
import ca.ulaval.glo4002.inn.domain.species.Species;
import ca.ulaval.glo4002.inn.domain.travellers.*;
import ca.ulaval.glo4002.inn.domain.travellers.actions.RequestStayAction;
import ca.ulaval.glo4002.inn.domain.travellers.stays.RoomPackage;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.request.StayRequest;
import ca.ulaval.glo4002.inn.interfaces.rest.mappers.StayMapper;
import jakarta.ws.rs.core.Response;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
    private static final boolean SHARED_ROOM = false;

    private static final StayRequest A_STAY_REQUEST = new StayRequest(
            AN_EXISTANCE_NUMBER,
            A_TRAVELLER_NAME,
            A_SPECIES,
            A_MASS,
            A_HOME_DIMENSION,
            A_ROOM_PACKAGE,
            A_NUMBER_OF_NIGHTS,
            SHARED_ROOM);

    @Mock
    private InnService innService;

    @Mock
    private RoomService roomService;

    @Mock
    private StayMapper stayMapper;

    @Mock
    private Species species;

    @InjectMocks
    private StayResource stayResource;

    private RequestStayAction aDemandStayAction;

    @BeforeEach
    void setUp() {
        aDemandStayAction = new RequestStayAction(
                new TravellerInfo(
                        new ExistenceNumber(AN_EXISTANCE_NUMBER),
                        A_TRAVELLER_NAME,
                        species,
                        A_MASS,
                        HomeDimension.fromString(A_HOME_DIMENSION)),
                RoomPackage.fromString(A_ROOM_PACKAGE),
                A_NUMBER_OF_NIGHTS);
        when(stayMapper.toAction(A_STAY_REQUEST)).thenReturn(aDemandStayAction);
    }

    @Test
    void whenBookStay_thenDelegatesBookAStayActionToRoomService() {
        stayResource.bookStay(A_STAY_REQUEST);

        verify(roomService).bookAStay(aDemandStayAction);
    }

    @Test
    void whenBookStay_thenReturnsAcceptedResponse() {
        Response response = stayResource.bookStay(A_STAY_REQUEST);

        assertEquals(Response.Status.ACCEPTED.getStatusCode(), response.getStatus());
    }
}
