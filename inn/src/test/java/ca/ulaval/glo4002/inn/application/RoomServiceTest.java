package ca.ulaval.glo4002.inn.application;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.FrontDesk;
import ca.ulaval.glo4002.inn.domain.Inn;
import ca.ulaval.glo4002.inn.domain.InnRepository;
import ca.ulaval.glo4002.inn.domain.rooms.Room;
import ca.ulaval.glo4002.inn.domain.rooms.RoomNumber;
import ca.ulaval.glo4002.inn.domain.rooms.actions.ConfigureRoomAction;
import ca.ulaval.glo4002.inn.domain.rooms.actions.ReconfigureRoomAction;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Ambiance;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Atmosphere;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Gravity;
import ca.ulaval.glo4002.inn.domain.rooms.settings.RoomPackage;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Temperature;
import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.HomeDimension;
import ca.ulaval.glo4002.inn.domain.travellers.Species;
import ca.ulaval.glo4002.inn.domain.travellers.TravellerInfo;
import ca.ulaval.glo4002.inn.domain.travellers.actions.RequestStayAction;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RoomServiceTest {

    private static final Room A_ROOM = new Room(new RoomNumber(1),
            new Ambiance(Atmosphere.HUMID, Gravity.HEAVY, Temperature.COLD), 2);
    private static final ConfigureRoomAction A_ROOM_CONFIGURATION = new ConfigureRoomAction(A_ROOM);
    private static final ReconfigureRoomAction A_ROOM_RECONFIGURATION = new ReconfigureRoomAction(A_ROOM);
    private static final RequestStayAction A_STAY_REQUEST_ACTION = new RequestStayAction(
            new TravellerInfo(new ExistenceNumber("EX-4417-Q"), "Aliqua", Species.QUIDAM, 100, HomeDimension.SALARIA),
            RoomPackage.COMFORT,
            3);

    @Mock
    private InnRepository repository;
    @Mock
    private Inn inn;
    @Mock
    private FrontDesk frontDesk;
    @InjectMocks
    private RoomService service;

    @BeforeEach
    void setUp() {
        when(repository.getInn()).thenReturn(inn);
        when(inn.getFrontDesk()).thenReturn(frontDesk);
    }

    @Test
    void whenRoomSetUp_thenConfigurationIsQueuedAsRoomAction() {
        service.setUpRoom(A_ROOM_CONFIGURATION);

        verify(frontDesk).addRoomAction(A_ROOM_CONFIGURATION);
    }

    @Test
    void whenRoomSetUp_thenInnIsSaved() {
        service.setUpRoom(A_ROOM_CONFIGURATION);

        verify(repository).save(inn);
    }

    @Test
    void whenRoomReconfigured_thenReconfigurationIsQueuedAsRoomAction() {
        service.reconfigureRoom(A_ROOM_RECONFIGURATION);

        verify(frontDesk).addRoomAction(A_ROOM_RECONFIGURATION);
    }

    @Test
    void whenRoomReconfigured_thenInnIsSaved() {
        service.reconfigureRoom(A_ROOM_RECONFIGURATION);

        verify(repository).save(inn);
    }

    @Test
    void whenStayBooked_thenRequestIsQueuedAsRoomAction() {
        service.bookAStay(A_STAY_REQUEST_ACTION);

        verify(frontDesk).addRoomAction(A_STAY_REQUEST_ACTION);
    }

    @Test
    void whenStayBooked_thenInnIsSaved() {
        service.bookAStay(A_STAY_REQUEST_ACTION);

        verify(repository).save(inn);
    }
}
