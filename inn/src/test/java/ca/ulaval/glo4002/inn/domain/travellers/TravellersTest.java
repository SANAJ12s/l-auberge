package ca.ulaval.glo4002.inn.domain.travellers;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.lastNightSummary.Departures;
import ca.ulaval.glo4002.inn.domain.nightLog.ArrivalFact;
import ca.ulaval.glo4002.inn.domain.nightLog.Fact;
import ca.ulaval.glo4002.inn.domain.nightLog.FactType;
import ca.ulaval.glo4002.inn.domain.nightLog.Facts;
import ca.ulaval.glo4002.inn.domain.pantry.Pantry;
import ca.ulaval.glo4002.inn.domain.rooms.Room;
import ca.ulaval.glo4002.inn.domain.rooms.RoomCapacity;
import ca.ulaval.glo4002.inn.domain.rooms.RoomNumber;
import ca.ulaval.glo4002.inn.domain.rooms.Rooms;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Ambiance;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Atmosphere;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Gravity;
import ca.ulaval.glo4002.inn.domain.rooms.settings.RoomPackage;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Status;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Temperature;
import ca.ulaval.glo4002.inn.domain.travellers.stays.RefusalReason;
import ca.ulaval.glo4002.inn.domain.travellers.stays.ReservedAtNight;
import ca.ulaval.glo4002.inn.domain.travellers.stays.Stay;
import ca.ulaval.glo4002.inn.domain.travellers.stays.StayDuration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TravellersTest {

    private static final ExistanceNumber UNUSED_EXISTANCE_NUMBER = new ExistanceNumber("EX-6769-P");
    private static final ExistanceNumber ANOTHER_EXISTANCE_NUMBER = new ExistanceNumber("EX-1234-A");
    private static final int A_NIGHT = 5;
    private static final ReservedAtNight A_RESERVATION_NIGHT = new ReservedAtNight(A_NIGHT - 1);
    private static final StayDuration A_STAY_DURATION = new StayDuration(3);
    private static final RoomPackage A_ROOM_PACKAGE = RoomPackage.COMFORT;
    private static final RoomNumber A_ROOM_NUMBER = new RoomNumber(1);
    private static final RoomCapacity A_ROOM_CAPACITY = new RoomCapacity(2);
    private static final Ambiance AN_AMBIANCE = new Ambiance(Atmosphere.HUMID, Gravity.HEAVY, Temperature.COLD);
    private static final TravellerName A_TRAVELLER_NAME = new TravellerName("Aliqua");
    private static final TravellerName A_NAME_LATER_IN_ALPHABET = new TravellerName("Zeta");
    private static final RefusalReason NO_REFUSAL_REASON = null;
    private static final Departures ANY_DEPARTURES = new Departures();
    private static final Facts ANY_FACTS = new Facts();
    private static final HomeDimension A_HOME_DIMENSION = HomeDimension.SALARIA;
    private static final TravellerMassKg A_MASS = new TravellerMassKg(100);

    @Mock
    Traveller traveller;

    @Mock
    Traveller anotherTraveller;

    @Mock
    ExistanceNumber existanceNumber;

    @Mock
    Pantry pantry;

    Travellers travellers;

    @BeforeEach
    void setUp() {
        travellers = new Travellers();
        when(traveller.getExistanceNumber()).thenReturn(existanceNumber);
    }

    @Test
    void whenCreateTraveller_thenGetsAddedToMap() {
        travellers.createTraveller(traveller);

        assertEquals(traveller, travellers.get(existanceNumber));
    }

    @Test
    void givenNoSuchTravellerInMap_whenFindTraveller_thenReturnsNull() {
        travellers.createTraveller(traveller);

        Traveller foundTraveller = travellers.findTraveller(UNUSED_EXISTANCE_NUMBER);

        assertEquals(null, foundTraveller);
    }

    @Test
    void givenTravellerInMap_whenFindTraveller_thenReturnsTraveller() {
        travellers.createTraveller(traveller);

        Traveller travellerFound = travellers.findTraveller(existanceNumber);

        assertEquals(traveller, travellerFound);
    }

    @Test
    void givenNoSuchTravellerInMap_whenFindOrCreateTraveller_thenGetsAddedToMap() {
        travellers.findOrCreateTraveller(traveller);

        Traveller travellerFound = travellers.findTraveller(existanceNumber);

        assertEquals(traveller, travellerFound);
    }

    @Test
    void givenNoSuchTravellerInMap_whenFindOrCreateTraveller_thenReturnsTraveller() {
        Traveller travellerFound = travellers.findOrCreateTraveller(traveller);

        assertEquals(traveller, travellerFound);
    }

    @Test
    void givenTravellerInMap_whenFindOrCreateTraveller_thenReturnsTraveller() {
        travellers.createTraveller(traveller);

        Traveller travellerFound = travellers.findOrCreateTraveller(traveller);

        assertEquals(traveller, travellerFound);
    }

    @Test
    void givenStayStartingAtNight_whenWelcomeWaitingTravellers_thenStayIsActive() {
        Stay stay = aStay(Status.BOOKED);
        when(traveller.findStayStartingAt(A_NIGHT)).thenReturn(stay);
        travellers.createTraveller(traveller);

        travellers.welcomeWaitingTravellers(A_NIGHT, ANY_DEPARTURES, ANY_FACTS);

        assertEquals(Status.ACTIVE, stay.getStatus());
    }

    @Test
    void givenStayStartingAtNight_whenWelcomeWaitingTravellers_thenArrivalFactIsAdded() {
        when(traveller.findStayStartingAt(A_NIGHT)).thenReturn(aStay(Status.BOOKED));
        when(traveller.getHomeDimension()).thenReturn(A_HOME_DIMENSION);
        when(traveller.getTravellerMassKg()).thenReturn(A_MASS);
        travellers.createTraveller(traveller);
        Facts facts = new Facts();

        travellers.welcomeWaitingTravellers(A_NIGHT, ANY_DEPARTURES, facts);

        ArrivalFact arrivalFact = (ArrivalFact) facts.getFirst();
        assertEquals(existanceNumber, arrivalFact.getExistanceNumber());
        assertEquals(A_HOME_DIMENSION, arrivalFact.getHomeDimension());
        assertEquals(A_MASS, arrivalFact.getTravellerMassKg());
    }

    @Test
    void givenNoStayStartingAtNight_whenWelcomeWaitingTravellers_thenNoFactIsAdded() {
        travellers.createTraveller(traveller);
        Facts facts = new Facts();

        travellers.welcomeWaitingTravellers(A_NIGHT, ANY_DEPARTURES, facts);

        assertTrue(facts.isEmpty());
    }

    @Test
    void givenStaySpentAtNight_whenBillOccupants_thenNightIsBilled() {
        Stay stay = aStay(Status.ACTIVE);
        when(traveller.findStaySpentAt(A_NIGHT)).thenReturn(stay);
        travellers.createTraveller(traveller);

        travellers.billOccupants(A_NIGHT);

        assertEquals(A_ROOM_PACKAGE.getPiecesPerNight().getAmount(), stay.getTotalBilledAmount().getAmount());
    }

    @Test
    void givenStayEndingAtNight_whenCheckoutOccupants_thenStayIsEnded() {
        Stay stay = aStay(Status.ACTIVE);
        when(traveller.findStayEndingAt(A_NIGHT)).thenReturn(stay);
        travellers.createTraveller(traveller);
        Rooms rooms = roomsWithTheTravellerAsOccupant();

        travellers.checkoutOccupants(A_NIGHT, rooms, ANY_DEPARTURES, ANY_FACTS);

        assertEquals(Status.ENDED, stay.getStatus());
    }

    @Test
    void givenStayEndingAtNight_whenCheckoutOccupants_thenPlaceIsReleased() {
        Stay stay = aStay(Status.ACTIVE);
        when(traveller.findStayEndingAt(A_NIGHT)).thenReturn(stay);
        travellers.createTraveller(traveller);
        Rooms rooms = roomsWithTheTravellerAsOccupant();

        travellers.checkoutOccupants(A_NIGHT, rooms, ANY_DEPARTURES, ANY_FACTS);

        assertTrue(rooms.get(A_ROOM_NUMBER).isEmpty());
    }

    @Test
    void givenStayEndingAtNight_whenCheckoutOccupants_thenDepartureFactIsAdded() {
        when(traveller.findStayEndingAt(A_NIGHT)).thenReturn(aStay(Status.ACTIVE));
        travellers.createTraveller(traveller);
        Rooms rooms = roomsWithTheTravellerAsOccupant();
        Facts facts = new Facts();

        travellers.checkoutOccupants(A_NIGHT, rooms, ANY_DEPARTURES, facts);

        Fact departureFact = facts.getFirst();
        assertEquals(FactType.TRAVELLER_LEFT, departureFact.getFactType());
        assertEquals(existanceNumber, departureFact.getExistanceNumber());
    }

    @Test
    void givenNoStayEndingAtNight_whenCheckoutOccupants_thenTravellerStaysInTheRoom() {
        travellers.createTraveller(traveller);
        Rooms rooms = roomsWithTheTravellerAsOccupant();

        travellers.checkoutOccupants(A_NIGHT, rooms, ANY_DEPARTURES, ANY_FACTS);

        assertFalse(rooms.get(A_ROOM_NUMBER).isEmpty());
    }

    @Test
    void givenNoStayEndingAtNight_whenCheckoutOccupants_thenNoFactIsAdded() {
        travellers.createTraveller(traveller);
        Rooms rooms = roomsWithTheTravellerAsOccupant();
        Facts facts = new Facts();

        travellers.checkoutOccupants(A_NIGHT, rooms, ANY_DEPARTURES, facts);

        assertTrue(facts.isEmpty());
    }

    @Test
    void whenServeOccupants_thenPreviousServingsAreCleared() {
        travellers.createTraveller(traveller);

        travellers.serveOccupants(pantry, A_NIGHT);

        verify(pantry).clearServings();
    }

    @Test
    void givenTravellerWithRoomPackage_whenServeOccupants_thenTravellerIsServed() {
        when(traveller.getCurrentRoomPackage()).thenReturn(A_ROOM_PACKAGE);
        travellers.createTraveller(traveller);

        travellers.serveOccupants(pantry, A_NIGHT);

        verify(traveller).serveTraveller(pantry, A_NIGHT);
    }

    @Test
    void givenTravellersWithSameRoomPackage_whenOrderByRoomPackage_thenTheyAreOrderedByName() {
        when(traveller.getCurrentRoomPackage()).thenReturn(A_ROOM_PACKAGE);
        when(traveller.getTravellerName()).thenReturn(A_TRAVELLER_NAME);
        when(anotherTraveller.getExistanceNumber()).thenReturn(ANOTHER_EXISTANCE_NUMBER);
        when(anotherTraveller.getCurrentRoomPackage()).thenReturn(A_ROOM_PACKAGE);
        when(anotherTraveller.getTravellerName()).thenReturn(A_NAME_LATER_IN_ALPHABET);
        travellers.createTraveller(anotherTraveller);
        travellers.createTraveller(traveller);

        List<Traveller> orderedTravellers = travellers.orderByRoomPackage();

        assertEquals(List.of(traveller, anotherTraveller), orderedTravellers);
    }

    private Stay aStay(Status status) {
        return new Stay(status, A_RESERVATION_NIGHT, A_ROOM_PACKAGE, A_STAY_DURATION, A_ROOM_NUMBER, NO_REFUSAL_REASON);
    }

    private Rooms roomsWithTheTravellerAsOccupant() {
        Room room = new Room(A_ROOM_NUMBER, AN_AMBIANCE, A_ROOM_CAPACITY);
        room.addOccupant(new Occupant(existanceNumber, A_TRAVELLER_NAME));
        Rooms rooms = new Rooms();
        rooms.configure(room);
        return rooms;
    }
}
