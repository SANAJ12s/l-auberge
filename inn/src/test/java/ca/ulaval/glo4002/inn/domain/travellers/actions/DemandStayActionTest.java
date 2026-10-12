package ca.ulaval.glo4002.inn.domain.travellers.actions;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.ActionContext;
import ca.ulaval.glo4002.inn.domain.pantry.Pantry;
import ca.ulaval.glo4002.inn.domain.rooms.Room;
import ca.ulaval.glo4002.inn.domain.rooms.RoomNumber;
import ca.ulaval.glo4002.inn.domain.rooms.Rooms;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.RejectedRooms;
import ca.ulaval.glo4002.inn.domain.rooms.settings.RoomPackage;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Status;
import ca.ulaval.glo4002.inn.domain.travellers.ExistanceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.HomeDimension;
import ca.ulaval.glo4002.inn.domain.travellers.Occupant;
import ca.ulaval.glo4002.inn.domain.travellers.Species;
import ca.ulaval.glo4002.inn.domain.travellers.Traveller;
import ca.ulaval.glo4002.inn.domain.travellers.TravellerMassKg;
import ca.ulaval.glo4002.inn.domain.travellers.TravellerName;
import ca.ulaval.glo4002.inn.domain.travellers.Travellers;
import ca.ulaval.glo4002.inn.domain.travellers.stays.RefusalReason;
import ca.ulaval.glo4002.inn.domain.travellers.stays.Stay;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DemandStayActionTest {

    private static final int AN_EXECUTION_NIGHT = 5;
    private static final ExistanceNumber AN_EXISTANCE_NUMBER = new ExistanceNumber("EX-4417-Q");
    private static final TravellerName A_TRAVELLER_NAME = new TravellerName("Aliqua");
    private static final Species A_SPECIES = Species.QUIDAM;
    private static final TravellerMassKg A_MASS = new TravellerMassKg(100);
    private static final HomeDimension A_HOME_DIMENSION = HomeDimension.SALARIA;
    private static final Traveller A_TRAVELLER = new Traveller(AN_EXISTANCE_NUMBER, A_TRAVELLER_NAME, A_SPECIES, A_MASS,
            A_HOME_DIMENSION);
    private static final Occupant THE_TRAVELLER_AS_OCCUPANT = new Occupant(AN_EXISTANCE_NUMBER, A_TRAVELLER_NAME);
    private static final RoomPackage A_ROOM_PACKAGE = RoomPackage.COMFORT;
    private static final RoomPackage AN_UNKNOWN_ROOM_PACKAGE = null;
    private static final int A_NUMBER_OF_NIGHTS = 3;
    private static final int ZERO_NIGHTS = 0;
    private static final RoomNumber A_ROOM_NUMBER = new RoomNumber(7);
    private static final Room NO_SUITABLE_ROOM = null;
    private static final DemandStayAction A_VALID_ACTION = new DemandStayAction(A_TRAVELLER, A_ROOM_PACKAGE,
            A_NUMBER_OF_NIGHTS);

    @Mock
    private Pantry pantry;
    @Mock
    private Rooms rooms;
    @Mock
    private RejectedRooms rejectedRooms;
    @Mock
    private Travellers travellers;
    @Mock
    private Traveller knownTraveller;
    @Mock
    private Room suitableRoom;
    @Captor
    private ArgumentCaptor<Stay> stayCaptor;
    private ActionContext context;

    @BeforeEach
    void setUp() {
        context = new ActionContext(AN_EXECUTION_NIGHT, pantry, rooms, rejectedRooms, travellers);
    }

    @Test
    void givenValidAction_whenExecuted_thenStayIsAddedToTheKnownTraveller() {
        when(travellers.findOrCreateTraveller(A_TRAVELLER)).thenReturn(knownTraveller);

        A_VALID_ACTION.execute(context);

        verify(knownTraveller).addStay(any());
    }

    @Test
    void givenValidAction_whenExecuted_thenStayIsReservedAtExecutionNight() {
        when(travellers.findOrCreateTraveller(A_TRAVELLER)).thenReturn(knownTraveller);

        A_VALID_ACTION.execute(context);

        assertEquals(AN_EXECUTION_NIGHT, addedStay().getReservedAtNight().night());
    }

    @Test
    void givenZeroNights_whenExecuted_thenTravellerIsNotRegistered() {
        DemandStayAction action = new DemandStayAction(A_TRAVELLER, A_ROOM_PACKAGE, ZERO_NIGHTS);

        action.execute(context);

        verify(travellers, never()).findOrCreateTraveller(any());
    }

    @Test
    void givenUnknownRoomPackage_whenExecuted_thenTravellerIsNotRegistered() {
        DemandStayAction action = new DemandStayAction(A_TRAVELLER, AN_UNKNOWN_ROOM_PACKAGE, A_NUMBER_OF_NIGHTS);

        action.execute(context);

        verify(travellers, never()).findOrCreateTraveller(any());
    }

    @Test
    void givenSuitableRoom_whenExecuted_thenStayIsBookedInThatRoom() {
        when(travellers.findOrCreateTraveller(A_TRAVELLER)).thenReturn(knownTraveller);
        when(rooms.findSuitableRoom(A_SPECIES)).thenReturn(suitableRoom);
        when(suitableRoom.getRoomNumber()).thenReturn(A_ROOM_NUMBER);

        A_VALID_ACTION.execute(context);

        Stay stay = addedStay();
        assertEquals(Status.BOOKED, stay.getStatus());
        assertEquals(A_ROOM_NUMBER, stay.getRoomNumber());
    }

    @Test
    void givenSuitableRoom_whenExecuted_thenPlaceIsRetainedForTheTraveller() {
        when(travellers.findOrCreateTraveller(A_TRAVELLER)).thenReturn(knownTraveller);
        when(rooms.findSuitableRoom(A_SPECIES)).thenReturn(suitableRoom);
        when(suitableRoom.getRoomNumber()).thenReturn(A_ROOM_NUMBER);

        A_VALID_ACTION.execute(context);

        verify(suitableRoom).addOccupant(THE_TRAVELLER_AS_OCCUPANT);
    }

    @Test
    void givenNoSuitableRoom_whenExecuted_thenStayIsRefusedForNoCompatibleRoom() {
        when(travellers.findOrCreateTraveller(A_TRAVELLER)).thenReturn(knownTraveller);
        when(rooms.findSuitableRoom(A_SPECIES)).thenReturn(NO_SUITABLE_ROOM);

        A_VALID_ACTION.execute(context);

        Stay stay = addedStay();
        assertEquals(Status.REFUSED, stay.getStatus());
        assertEquals(RefusalReason.NO_COMPATIBLE_ROOM, stay.getRefusalReason());
    }

    @Test
    void givenTravellerAlreadyStaying_whenExecuted_thenStayIsRefusedForAlreadyStaying() {
        when(travellers.findOrCreateTraveller(A_TRAVELLER)).thenReturn(knownTraveller);
        when(rooms.findSuitableRoom(A_SPECIES)).thenReturn(suitableRoom);
        when(knownTraveller.hasAlreadyBookedAStay()).thenReturn(true);

        A_VALID_ACTION.execute(context);

        Stay stay = addedStay();
        assertEquals(Status.REFUSED, stay.getStatus());
        assertEquals(RefusalReason.ALREADY_STAYING, stay.getRefusalReason());
    }

    @Test
    void givenTravellerAlreadyStaying_whenExecuted_thenNoPlaceIsRetained() {
        when(travellers.findOrCreateTraveller(A_TRAVELLER)).thenReturn(knownTraveller);
        when(rooms.findSuitableRoom(A_SPECIES)).thenReturn(suitableRoom);
        when(knownTraveller.hasAlreadyBookedAStay()).thenReturn(true);

        A_VALID_ACTION.execute(context);

        verify(suitableRoom, never()).addOccupant(any());
    }

    private Stay addedStay() {
        verify(knownTraveller).addStay(stayCaptor.capture());
        return stayCaptor.getValue();
    }
}
