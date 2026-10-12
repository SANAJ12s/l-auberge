package ca.ulaval.glo4002.inn.domain.travellers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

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
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TravellersTest {

    private static final ExistanceNumber UNUSED_EXISTANCE_NUMBER = new ExistanceNumber("EX-6769-P");
    private static final int A_NIGHT = 5;
    private static final ReservedAtNight A_RESERVATION_NIGHT = new ReservedAtNight(A_NIGHT - 1);
    private static final StayDuration A_STAY_DURATION = new StayDuration(3);
    private static final RoomPackage A_ROOM_PACKAGE = RoomPackage.COMFORT;
    private static final RoomNumber A_ROOM_NUMBER = new RoomNumber(1);
    private static final RoomCapacity A_ROOM_CAPACITY = new RoomCapacity(2);
    private static final Ambiance AN_AMBIANCE = new Ambiance(Atmosphere.HUMID, Gravity.HEAVY, Temperature.COLD);
    private static final TravellerName A_TRAVELLER_NAME = new TravellerName("Aliqua");
    private static final RefusalReason NO_REFUSAL_REASON = null;

    @Mock
    Traveller traveller;

    @Mock
    ExistanceNumber existanceNumber;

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

        travellers.welcomeWaitingTravellers(A_NIGHT);

        assertEquals(Status.ACTIVE, stay.getStatus());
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

        travellers.checkoutOccupants(A_NIGHT, rooms);

        assertEquals(Status.ENDED, stay.getStatus());
    }

    @Test
    void givenStayEndingAtNight_whenCheckoutOccupants_thenPlaceIsReleased() {
        Stay stay = aStay(Status.ACTIVE);
        when(traveller.findStayEndingAt(A_NIGHT)).thenReturn(stay);
        travellers.createTraveller(traveller);
        Rooms rooms = roomsWithTheTravellerAsOccupant();

        travellers.checkoutOccupants(A_NIGHT, rooms);

        assertTrue(rooms.get(A_ROOM_NUMBER).isEmpty());
    }

    @Test
    void givenNoStayEndingAtNight_whenCheckoutOccupants_thenTravellerStaysInTheRoom() {
        travellers.createTraveller(traveller);
        Rooms rooms = roomsWithTheTravellerAsOccupant();

        travellers.checkoutOccupants(A_NIGHT, rooms);

        assertFalse(rooms.get(A_ROOM_NUMBER).isEmpty());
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
