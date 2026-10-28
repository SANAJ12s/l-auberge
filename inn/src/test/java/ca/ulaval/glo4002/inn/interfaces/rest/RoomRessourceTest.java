package ca.ulaval.glo4002.inn.interfaces.rest;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.application.InnService;
import ca.ulaval.glo4002.inn.application.RoomService;
import ca.ulaval.glo4002.inn.domain.rooms.Room;
import ca.ulaval.glo4002.inn.domain.rooms.RoomNumber;
import ca.ulaval.glo4002.inn.domain.rooms.actions.ConfigureRoomAction;
import ca.ulaval.glo4002.inn.domain.rooms.actions.ReconfigureRoomAction;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Ambiance;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Atmosphere;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Gravity;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Temperature;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.request.RoomReconfigurationRequest;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.request.RoomRequest;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.rooms.RoomsResponse;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.travellers.OccupantResponse;
import ca.ulaval.glo4002.inn.interfaces.rest.mappers.RoomMapper;
import jakarta.ws.rs.core.Response;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class RoomRessourceTest {

    private static final int A_ROOM_NUMBER = 42;
    private static final String AN_ATMOSPHERE = Atmosphere.HUMID.toString();
    private static final String A_GRAVITY = Gravity.HEAVY.toString();
    private static final String A_TEMPERATURE = Temperature.COLD.toString();
    private static final int A_CAPACITY = 4;
    private static final int A_FREE_PLACES = 1;

    private static final RoomRequest A_ROOM_REQUEST = new RoomRequest(
            A_ROOM_NUMBER, AN_ATMOSPHERE, A_GRAVITY, A_TEMPERATURE, A_CAPACITY);
    private static final RoomReconfigurationRequest A_ROOM_RECONFIGURATION_REQUEST = new RoomReconfigurationRequest(
            AN_ATMOSPHERE, A_GRAVITY, A_TEMPERATURE, A_CAPACITY);

    private static final Room A_ROOM = new Room(
            new RoomNumber(A_ROOM_NUMBER),
            new Ambiance(Atmosphere.HUMID, Gravity.HEAVY, Temperature.COLD),
            A_CAPACITY);
    private static final ConfigureRoomAction A_ROOM_CONFIGURATION = new ConfigureRoomAction(A_ROOM);
    private static final ReconfigureRoomAction A_ROOM_RECONFIGURATION = new ReconfigureRoomAction(A_ROOM);
    private static final String AN_EXISTENCE_NUMBER = "existence-1";
    private static final String A_TRAVELLER_NAME = "Gandalf";
    private static final OccupantResponse AN_OCCUPANT_RESPONSE = new OccupantResponse(AN_EXISTENCE_NUMBER,
            A_TRAVELLER_NAME);
    private static final List<OccupantResponse> SOME_OCCUPANTS = List.of(AN_OCCUPANT_RESPONSE);

    private static final Boolean NOT_CLEANED_LAST_NIGHT = false;

    private static final RoomsResponse A_ROOM_RESPONSE = new RoomsResponse(
            A_ROOM_NUMBER,
            NOT_CLEANED_LAST_NIGHT,
            AN_ATMOSPHERE,
            A_GRAVITY,
            A_TEMPERATURE,
            A_CAPACITY,
            A_FREE_PLACES,
            SOME_OCCUPANTS);
    private static final Response ACCEPTED_RESPONSE = Response.accepted(A_ROOM_RESPONSE).build();
    private static final Response OK_RESPONSE = Response.ok(A_ROOM_RESPONSE).build();
    @Mock
    private InnService service;
    @Mock
    private RoomService roomService;
    @Mock
    private RoomMapper mapper;
    @InjectMocks
    private RoomResource resource;

    @Test
    void whenConfigureRoom_thenDelegateToInnService() {
        when(mapper.toAction(A_ROOM_REQUEST)).thenReturn(A_ROOM_CONFIGURATION);

        resource.configureRoom(A_ROOM_REQUEST);

        verify(roomService).setUpRoom(A_ROOM_CONFIGURATION);
    }

    @Test
    void whenConfigureRoom_thenReturnAcceptedStatus() {
        Response response = resource.configureRoom(A_ROOM_REQUEST);

        assertEquals(ACCEPTED_RESPONSE.getStatus(), response.getStatus());
    }

    @Test
    void whenReConfigureRoom_thenDelegateToInnService() {
        when(mapper.toAction(A_ROOM_NUMBER, A_ROOM_RECONFIGURATION_REQUEST)).thenReturn(A_ROOM_RECONFIGURATION);

        resource.reconfigureRoom(A_ROOM_NUMBER, A_ROOM_RECONFIGURATION_REQUEST);

        verify(roomService).reconfigureRoom(A_ROOM_RECONFIGURATION);
    }

    @Test
    void whenReconfigureRoom_thenReturnAcceptedStatus() {
        Response response = resource.reconfigureRoom(A_ROOM_NUMBER, A_ROOM_RECONFIGURATION_REQUEST);

        assertEquals(ACCEPTED_RESPONSE.getStatus(), response.getStatus());
    }

    @Test
    void whenShowtRooms_thenDelegateToInnService() {
        resource.showRooms();

        verify(service).getRooms();
    }

    @Test
    void whenShowtRooms_thenReturnOKStatus() {
        Response response = resource.showRooms();

        assertEquals(OK_RESPONSE.getStatus(), response.getStatus());
    }

    @Test
    void whenShowtRejectedRooms_thenDelegateToInnService() {
        resource.showRejectedRooms();

        verify(service).getRejectedRooms();
    }

    @Test
    void whenShowtRejectedRooms_thenReturnOKStatus() {
        Response response = resource.showRejectedRooms();

        assertEquals(OK_RESPONSE.getStatus(), response.getStatus());
    }

}
