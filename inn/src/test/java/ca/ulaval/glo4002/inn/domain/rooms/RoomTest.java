package ca.ulaval.glo4002.inn.domain.rooms;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.rooms.settings.Atmosphere;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Gravity;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Requirements;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Temperature;
import ca.ulaval.glo4002.inn.domain.species.Species;
import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.Occupant;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RoomTest {

    private static final RoomNumber A_ROOM_NUMBER = new RoomNumber(1);
    private static final RoomNumber ANOTHER_ROOM_NUMBER = new RoomNumber(2);
    private static final RoomNumber AN_INVALID_ROOM_NUMBER = new RoomNumber(0);
    private static final Requirements STANDARD_REQUIREMENTS = new Requirements(Atmosphere.STANDARD, Gravity.NORMAL,
            Temperature.TEMPERATE);
    private static final int A_ROOM_CAPACITY = 5;
    private static final int TWO_PLACES = 2;
    private static final int A_NEGATIVE_ROOM_CAPACITY = -1;
    private static final ExistenceNumber AN_EXISTENCE_NUMBER = new ExistenceNumber("EX-01");
    private static final Occupant AN_OCCUPANT = new Occupant(AN_EXISTENCE_NUMBER, "Aliqua");
    private static final Occupant ANOTHER_OCCUPANT = new Occupant(new ExistenceNumber("EX-02"),
            "Cyd");
    private static final ExistenceNumber A_NOT_YET_ARRIVED_EXISTENCE_NUMBER = new ExistenceNumber("EX-03");
    private static final String A_TRAVELLER_NAME = "Brann";
    private static final String ANOTHER_TRAVELLER_NAME = "Ortie";
    private static final int ONE_PRESENT_OCCUPANT = 1;

    @Mock
    private Species species;
    private Room room;

    @BeforeEach
    public void setUp() {
        room = new Room(A_ROOM_NUMBER, STANDARD_REQUIREMENTS, A_ROOM_CAPACITY);
    }

    @Test
    public void givenValidRoomAttributes_whenIsValidRoom_thenReturnTrue() {
        boolean isValid = room.isValidRoom();

        assertTrue(isValid);
    }

    @Test
    public void givenInvalidRoomNumber_whenIsValidRoom_thenReturnFalse() {
        Room room = new Room(AN_INVALID_ROOM_NUMBER, STANDARD_REQUIREMENTS, A_ROOM_CAPACITY);

        boolean isValid = room.isValidRoom();

        assertFalse(isValid);
    }

    @Test
    public void givenInvalidRoomCapacity_whenIsValidRoom_thenReturnFalse() {
        Room room = new Room(A_ROOM_NUMBER, STANDARD_REQUIREMENTS, A_NEGATIVE_ROOM_CAPACITY);

        boolean isValid = room.isValidRoom();

        assertFalse(isValid);
    }

    @Test
    void givenEmptyRoom_whenCheckingFreePlace_thenHasFreeSpace() {
        Room room = new Room(A_ROOM_NUMBER, STANDARD_REQUIREMENTS, A_ROOM_CAPACITY);

        assertTrue(room.hasFreePlace());
    }

    @Test
    void givenFullRoom_whenCheckingFreePlace_thenNoFreeSpace() {
        Room room = new Room(A_ROOM_NUMBER, STANDARD_REQUIREMENTS, TWO_PLACES);
        room.addOccupant(AN_OCCUPANT);
        room.addOccupant(ANOTHER_OCCUPANT);

        assertFalse(room.hasFreePlace());
    }

    @Test
    void whenOccupantIsAdded_thenOneLessPlaceIsFree() {
        Room room = new Room(A_ROOM_NUMBER, STANDARD_REQUIREMENTS, TWO_PLACES);
        room.addOccupant(AN_OCCUPANT);

        assertEquals(TWO_PLACES - 1, room.getRoomFreeSpaces());
    }

    @Test
    void whenReleasingPlace_thenOnlySelectedOccupantIsRemoved() {
        room.addOccupant(AN_OCCUPANT);
        room.addOccupant(ANOTHER_OCCUPANT);

        room.releasePlace(AN_EXISTENCE_NUMBER);

        assertEquals(List.of(ANOTHER_OCCUPANT), room.getOccupants());
    }

    @Test
    void givenOccupantNotYetArrived_whenHasPresentOccupant_thenFalse() {
        room.addOccupant(new Occupant(AN_EXISTENCE_NUMBER, A_TRAVELLER_NAME));

        boolean hasPresentOccupant = room.hasPresentOccupant();

        assertFalse(hasPresentOccupant);
    }

    @Test
    void givenOneArrivedOccupantOutOfTwo_whenCountPresentOccupants_thenCountsOne() {
        room.addOccupant(new Occupant(AN_EXISTENCE_NUMBER, A_TRAVELLER_NAME));
        room.addOccupant(new Occupant(A_NOT_YET_ARRIVED_EXISTENCE_NUMBER, ANOTHER_TRAVELLER_NAME));
        room.checkIn(AN_EXISTENCE_NUMBER);

        int presentOccupants = room.countPresentOccupants();

        assertEquals(ONE_PRESENT_OCCUPANT, presentOccupants);
    }

    @Test
    void givenASpeciesSuitedToItsRequirements_whenIsSuitableFor_thenTrue() {
        when(species.isSuitedTo(STANDARD_REQUIREMENTS)).thenReturn(true);

        boolean suitable = room.isSuitableFor(species);

        assertTrue(suitable);
    }

    @Test
    void givenASpeciesNotSuitedToItsRequirements_whenIsSuitableFor_thenFalse() {
        when(species.isSuitedTo(STANDARD_REQUIREMENTS)).thenReturn(false);

        boolean suitable = room.isSuitableFor(species);

        assertFalse(suitable);
    }

    @Test
    void whenMovingOccupant_thenOccupantLeavesTheRoom() {
        Room destination = new Room(ANOTHER_ROOM_NUMBER, STANDARD_REQUIREMENTS, A_ROOM_CAPACITY);
        room.addOccupant(AN_OCCUPANT);

        room.moveOccupantTo(AN_EXISTENCE_NUMBER, destination);

        assertTrue(room.isEmpty());
    }

    @Test
    void givenOccupantHoldingRoomPrivately_whenMovingOccupant_thenDestinationIsPrivatelyHeld() {
        Room destination = new Room(ANOTHER_ROOM_NUMBER, STANDARD_REQUIREMENTS, A_ROOM_CAPACITY);
        room.addOccupant(new Occupant(AN_EXISTENCE_NUMBER, A_TRAVELLER_NAME, true, true));

        room.moveOccupantTo(AN_EXISTENCE_NUMBER, destination);

        assertTrue(destination.isPrivatelyHeldBy(AN_EXISTENCE_NUMBER));
    }

    @Test
    void givenACopy_whenCheckingInTheCopy_thenTheOriginalOccupantIsNotPresent() {
        room.addOccupant(new Occupant(AN_EXISTENCE_NUMBER, A_TRAVELLER_NAME));
        Room copy = room.copy();

        copy.checkIn(AN_EXISTENCE_NUMBER);

        assertFalse(room.hasPresentOccupant());
    }
}
