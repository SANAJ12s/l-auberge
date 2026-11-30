package ca.ulaval.glo4002.inn.domain.travellers;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.lastNightSummary.Serving;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.Servings;
import ca.ulaval.glo4002.inn.domain.nightLog.ArrivalFact;
import ca.ulaval.glo4002.inn.domain.nightLog.Fact;
import ca.ulaval.glo4002.inn.domain.nightLog.FactLog;
import ca.ulaval.glo4002.inn.domain.nightLog.FactType;
import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.pantry.Pantry;
import ca.ulaval.glo4002.inn.domain.rooms.Room;
import ca.ulaval.glo4002.inn.domain.rooms.RoomNumber;
import ca.ulaval.glo4002.inn.domain.rooms.Rooms;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Atmosphere;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Gravity;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Requirements;
import ca.ulaval.glo4002.inn.domain.rooms.settings.RoomPackage;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Status;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Temperature;
import ca.ulaval.glo4002.inn.domain.species.Species;
import ca.ulaval.glo4002.inn.domain.species.SpeciesType;
import ca.ulaval.glo4002.inn.domain.travellers.exceptions.TravellerNotFoundException;
import ca.ulaval.glo4002.inn.domain.travellers.stays.Reservation;
import ca.ulaval.glo4002.inn.domain.travellers.stays.Stay;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.Amenity;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.AmenityType;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.rejections.AmenityRefusal;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.rejections.RejectedAmenities;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.rejections.RejectedAmenity;
import ca.ulaval.glo4002.inn.domain.travellers.stays.states.ActiveState;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TravellersTest {

    private static final ExistenceNumber UNUSED_EXISTENCE_NUMBER = new ExistenceNumber("EX-6769-P");
    private static final ExistenceNumber ANOTHER_EXISTENCE_NUMBER = new ExistenceNumber("EX-1234-A");
    private static final ExistenceNumber AN_EXISTENCE_NUMBER = new ExistenceNumber("EX-4417-Q");
    private static final int A_NIGHT = 5;
    private static final int A_RESERVATION_NIGHT = A_NIGHT - 1;
    private static final int A_STAY_DURATION = 3;
    private static final RoomPackage A_ROOM_PACKAGE = RoomPackage.COMFORT;
    private static final RoomNumber A_ROOM_NUMBER = new RoomNumber(1);
    private static final int A_ROOM_CAPACITY = 2;
    private static final Requirements AN_REQUIREMENTS = new Requirements(Atmosphere.HUMID, Gravity.HEAVY,
            Temperature.COLD);
    private static final String A_TRAVELLER_NAME = "Aliqua";
    private static final String A_NAME_LATER_IN_ALPHABET = "Zeta";
    private static final FactLog ANY_FACT_LOG = new FactLog();
    private static final HomeDimension A_HOME_DIMENSION = HomeDimension.SALARIA;
    private static final SpeciesType A_SPECIES_TYPE = SpeciesType.QUIDAM;
    private static final int A_MASS_KG = 100;
    private static final int NO_DEMAND = 0;
    private static final int A_SHARE = 2;
    private static final Serving A_SERVING = new Serving(AN_EXISTENCE_NUMBER, FoodType.MEAT, A_SHARE, A_SHARE);
    private static final AmenityType AN_AMENITY_TYPE = AmenityType.HALF_BOARD;

    @Mock
    Traveller traveller;

    @Mock
    Traveller anotherTraveller;

    @Mock
    ExistenceNumber existenceNumber;

    @Mock
    Pantry pantry;

    @Mock
    Rooms rooms;

    @Mock
    Species species;

    @Mock
    Amenity amenity;

    Travellers travellers;

    TravellerInfo aTravellerInfo;

    @BeforeEach
    void setUp() {
        travellers = new Travellers();
        when(traveller.getExistenceNumber()).thenReturn(existenceNumber);
        aTravellerInfo = new TravellerInfo(AN_EXISTENCE_NUMBER, A_TRAVELLER_NAME, species, 100,
                HomeDimension.SALARIA);
    }

    @Test
    void whenCreateTraveller_thenCanBeFoundByExistenceNumber() {
        travellers.createTraveller(traveller);

        assertEquals(traveller, travellers.findTraveller(existenceNumber));
    }

    @Test
    void givenNoSuchTraveller_whenFindTraveller_thenThrowsException() {
        travellers.createTraveller(traveller);

        Executable findTraveller = () -> travellers.findTraveller(UNUSED_EXISTENCE_NUMBER);

        assertThrows(TravellerNotFoundException.class, findTraveller);
    }

    @Test
    void givenNoSuchTraveller_whenFindTraveller_thenMessageNamesTheExistenceNumber() {
        travellers.createTraveller(traveller);
        Executable findTraveller = () -> travellers.findTraveller(UNUSED_EXISTENCE_NUMBER);

        TravellerNotFoundException exception = assertThrows(TravellerNotFoundException.class, findTraveller);

        assertEquals("traveller with existence number " + UNUSED_EXISTENCE_NUMBER.value() + " not found",
                exception.getMessage());
    }

    @Test
    void givenTravellerInMap_whenFindTraveller_thenReturnsTraveller() {
        travellers.createTraveller(traveller);

        Traveller travellerFound = travellers.findTraveller(existenceNumber);

        assertEquals(traveller, travellerFound);
    }

    @Test
    void givenNoSuchTraveller_whenFindOrCreateTraveller_thenTravellerIsCreatedWithTheExistenceNumber() {
        travellers.createTraveller(traveller);

        Traveller createdTraveller = travellers.findOrCreateTraveller(aTravellerInfo);

        assertEquals(AN_EXISTENCE_NUMBER, createdTraveller.getExistenceNumber());
    }

    @Test
    void givenNoSuchTraveller_whenFindOrCreateTraveller_thenTravellerCanBeFoundAfterwards() {
        travellers.createTraveller(traveller);
        Traveller createdTraveller = travellers.findOrCreateTraveller(aTravellerInfo);

        Traveller travellerFound = travellers.findTraveller(AN_EXISTENCE_NUMBER);

        assertSame(createdTraveller, travellerFound);
    }

    @Test
    void givenTravellerWithThatExistenceNumber_whenFindOrCreateTraveller_thenExistingTravellerIsReturned() {
        travellers.createTraveller(traveller);
        Traveller existingTraveller = travellers.findOrCreateTraveller(aTravellerInfo);

        Traveller travellerFound = travellers.findOrCreateTraveller(aTravellerInfo);

        assertSame(existingTraveller, travellerFound);
    }

    @Test
    void givenStayStartingAtNight_whenCheckinWaitingTravellers_thenStayIsActive() {
        Stay stay = aBookedStay();
        when(traveller.findStayStartingAt(A_NIGHT)).thenReturn(stay);
        travellers.createTraveller(traveller);

        travellers.checkinWaitingTravellers(A_NIGHT, rooms, ANY_FACT_LOG);

        assertEquals(Status.ACTIVE, stay.getStatus());
    }

    @Test
    void givenStayStartingAtNight_whenCheckinWaitingTravellers_thenArrivalFactIsAdded() {
        when(traveller.findStayStartingAt(A_NIGHT)).thenReturn(aBookedStay());
        when(traveller.getHomeDimension()).thenReturn(A_HOME_DIMENSION);
        when(traveller.getSpeciesType()).thenReturn(A_SPECIES_TYPE);
        when(traveller.getTravellerMassKg()).thenReturn(A_MASS_KG);
        travellers.createTraveller(traveller);
        FactLog factLog = new FactLog();

        travellers.checkinWaitingTravellers(A_NIGHT, rooms, factLog);

        ArrivalFact arrivalFact = (ArrivalFact) factLog.getAll().getFirst();
        assertEquals(existenceNumber, arrivalFact.getExistenceNumber());
        assertEquals(A_HOME_DIMENSION, arrivalFact.getHomeDimension());
        assertEquals(A_SPECIES_TYPE, arrivalFact.getSpeciesType());
        assertEquals(A_MASS_KG, arrivalFact.getTravellerMassKg());
    }

    @Test
    void givenNoStayStartingAtNight_whenCheckinWaitingTravellers_thenNoFactIsAdded() {
        travellers.createTraveller(traveller);
        FactLog factLog = new FactLog();

        travellers.checkinWaitingTravellers(A_NIGHT, rooms, factLog);

        assertTrue(factLog.getAll().isEmpty());
    }

    @Test
    void givenStayStartingAtNight_whenCheckinWaitingTravellers_thenTravellerIsCheckedInHisRoom() {
        when(traveller.findStayStartingAt(A_NIGHT)).thenReturn(aBookedStay());
        travellers.createTraveller(traveller);

        travellers.checkinWaitingTravellers(A_NIGHT, rooms, ANY_FACT_LOG);

        verify(rooms).checkIn(A_ROOM_NUMBER, existenceNumber);
    }

    @Test
    void givenStaySpentAtNight_whenBillOccupants_thenNightIsBilled() {
        Stay stay = anActiveStay();
        when(traveller.findStaySpentAt(A_NIGHT)).thenReturn(stay);
        travellers.createTraveller(traveller);

        travellers.billOccupants(A_NIGHT);

        assertEquals(A_ROOM_PACKAGE.getPiecesPerNight().getAmount(), stay.getTotalBilledAmount().getAmount());
    }

    @Test
    void givenStayEndingAtNight_whenCheckoutOccupants_thenStayIsEnded() {
        Stay stay = anActiveStay();
        when(traveller.findStayEndingAt(A_NIGHT)).thenReturn(stay);
        travellers.createTraveller(traveller);

        travellers.checkoutOccupants(A_NIGHT, rooms, ANY_FACT_LOG);

        assertEquals(Status.ENDED, stay.getStatus());
    }

    @Test
    void givenStayEndingAtNight_whenCheckoutOccupants_thenPlaceIsReleased() {
        Stay stay = anActiveStay();
        when(traveller.findStayEndingAt(A_NIGHT)).thenReturn(stay);
        travellers.createTraveller(traveller);

        travellers.checkoutOccupants(A_NIGHT, rooms, ANY_FACT_LOG);

        verify(rooms).releasePlace(A_ROOM_NUMBER, existenceNumber);
    }

    @Test
    void givenStayEndingAtNight_whenCheckoutOccupants_thenDepartureFactIsAdded() {
        when(traveller.findStayEndingAt(A_NIGHT)).thenReturn(anActiveStay());
        travellers.createTraveller(traveller);
        FactLog factLog = new FactLog();

        travellers.checkoutOccupants(A_NIGHT, rooms, factLog);

        Fact departureFact = factLog.getAll().getFirst();
        assertEquals(FactType.TRAVELLER_LEFT, departureFact.getFactType());
        assertEquals(existenceNumber, departureFact.getExistenceNumber());
    }

    @Test
    void givenNoStayEndingAtNight_whenCheckoutOccupants_thenTravellerStaysInTheRoom() {
        travellers.createTraveller(traveller);

        travellers.checkoutOccupants(A_NIGHT, rooms, ANY_FACT_LOG);

        verify(rooms, never()).releasePlace(any(), any());
    }

    @Test
    void givenNoStayEndingAtNight_whenCheckoutOccupants_thenNoFactIsAdded() {
        travellers.createTraveller(traveller);
        FactLog factLog = new FactLog();

        travellers.checkoutOccupants(A_NIGHT, rooms, factLog);

        assertTrue(factLog.getAll().isEmpty());
    }

    @Test
    void givenADirtyRoom_whenCheckoutOccupants_thenOccupantLeavesDisgusted() {
        travellers.createTraveller(traveller);
        Room room = aRoomOccupiedByTheTraveller();
        room.markUncleaned();
        when(rooms.getAll()).thenReturn(List.of(room));

        travellers.checkoutOccupants(A_NIGHT, rooms, ANY_FACT_LOG);

        verify(traveller).leaveDisgusted(A_NIGHT);
    }

    @Test
    void givenACleanedRoom_whenCheckoutOccupants_thenOccupantDoesNotLeaveDisgusted() {
        travellers.createTraveller(traveller);
        Room room = aRoomOccupiedByTheTraveller();
        room.markCleaned();
        when(rooms.getAll()).thenReturn(List.of(room));

        travellers.checkoutOccupants(A_NIGHT, rooms, ANY_FACT_LOG);

        verify(traveller, never()).leaveDisgusted(anyInt());
    }

    @Test
    void givenAServedTraveller_whenGetServings_thenHoldsHisServing() {
        givenAServedTraveller();

        travellers.serveOccupants(pantry, A_NIGHT);

        assertEquals(List.of(A_SERVING), travellers.getServings().getAllServings());
    }

    @Test
    void whenServeOccupants_thenPreviousServingsAreCleared() {
        givenAServedTraveller();

        travellers.serveOccupants(pantry, A_NIGHT);
        travellers.serveOccupants(pantry, A_NIGHT);

        assertEquals(List.of(A_SERVING), travellers.getServings().getAllServings());
    }

    @Test
    void givenTravellerWithRoomPackage_whenServeOccupants_thenTravellerIsServed() {
        when(traveller.getCurrentRoomPackage()).thenReturn(A_ROOM_PACKAGE);
        travellers.createTraveller(traveller);

        travellers.serveOccupants(pantry, A_NIGHT);

        verify(traveller).serveTraveller(eq(pantry), eq(A_NIGHT), any(Servings.class));
    }

    @Test
    void givenTravellersWithSameRoomPackage_whenPresentOrderByRoomPackage_thenTheyAreOrderedByName() {
        when(traveller.getCurrentRoomPackage()).thenReturn(A_ROOM_PACKAGE);
        when(traveller.getTravellerName()).thenReturn(A_TRAVELLER_NAME);
        when(anotherTraveller.getExistenceNumber()).thenReturn(ANOTHER_EXISTENCE_NUMBER);
        when(anotherTraveller.getCurrentRoomPackage()).thenReturn(A_ROOM_PACKAGE);
        when(anotherTraveller.getTravellerName()).thenReturn(A_NAME_LATER_IN_ALPHABET);
        travellers.createTraveller(anotherTraveller);
        travellers.createTraveller(traveller);

        List<Traveller> presentTravellers = travellers.presentOrderByRoomPackage();

        assertEquals(List.of(traveller, anotherTraveller), presentTravellers);
    }

    @Test
    void givenTravellerWithoutCurrentStay_whenPresentOrderByRoomPackage_thenTravellerIsLeftOut() {
        travellers.createTraveller(traveller);

        List<Traveller> presentTravellers = travellers.presentOrderByRoomPackage();

        assertTrue(presentTravellers.isEmpty());
    }

    @Test
    void givenAbsentTraveller_whenDemandFor_thenHisNeedIsNotCounted() {
        when(traveller.occupiesARoom()).thenReturn(false);
        travellers.createTraveller(traveller);

        int demand = travellers.demandFor(FoodType.MEAT, A_NIGHT);

        assertEquals(NO_DEMAND, demand);
    }

    @Test
    void givenPresentTraveller_whenDemandFor_thenHisDemandIsCounted() {
        when(traveller.occupiesARoom()).thenReturn(true);
        when(traveller.demandFor(FoodType.MEAT, A_NIGHT)).thenReturn(A_SHARE);
        travellers.createTraveller(traveller);

        int demand = travellers.demandFor(FoodType.MEAT, A_NIGHT);

        assertEquals(A_SHARE, demand);
    }

    @Test
    void givenAKnownTraveller_whenSubscribeAmenity_thenTravellerSubscribesIt() {
        travellers.createTraveller(traveller);
        RejectedAmenities rejectedAmenities = new RejectedAmenities();

        travellers.subscribeAmenity(existenceNumber, amenity, A_NIGHT, rejectedAmenities);

        verify(traveller).subscribeAmenity(amenity, A_NIGHT, rejectedAmenities);
    }

    @Test
    void givenAnUnknownTraveller_whenSubscribeAmenity_thenSubscriptionIsRejectedAsStayNotOngoing() {
        travellers.createTraveller(traveller);
        when(amenity.type()).thenReturn(AN_AMENITY_TYPE);
        RejectedAmenities rejectedAmenities = new RejectedAmenities();

        travellers.subscribeAmenity(UNUSED_EXISTENCE_NUMBER, amenity, A_NIGHT, rejectedAmenities);

        assertEquals(List.of(new RejectedAmenity(UNUSED_EXISTENCE_NUMBER, AN_AMENITY_TYPE, A_NIGHT,
                AmenityRefusal.STAY_NOT_ONGOING)), rejectedAmenities.getAll());
    }

    private Stay aBookedStay() {
        return Stay.booked(aReservation(), A_ROOM_NUMBER);
    }

    private Stay anActiveStay() {
        Reservation reservation = aReservation();
        return new Stay(reservation, new ActiveState(reservation.period()), A_ROOM_NUMBER);
    }

    private Reservation aReservation() {
        return new Reservation(A_RESERVATION_NIGHT, A_ROOM_PACKAGE, A_STAY_DURATION, false);
    }

    private void givenAServedTraveller() {
        when(traveller.getCurrentRoomPackage()).thenReturn(A_ROOM_PACKAGE);
        doAnswer(invocation -> {
            invocation.getArgument(2, Servings.class).addServing(A_SERVING);
            return null;
        }).when(traveller).serveTraveller(eq(pantry), eq(A_NIGHT), any());
        travellers.createTraveller(traveller);
    }

    private Room aRoomOccupiedByTheTraveller() {
        Room room = new Room(A_ROOM_NUMBER, AN_REQUIREMENTS, A_ROOM_CAPACITY);
        room.addOccupant(new Occupant(existenceNumber, A_TRAVELLER_NAME));
        return room;
    }
}
