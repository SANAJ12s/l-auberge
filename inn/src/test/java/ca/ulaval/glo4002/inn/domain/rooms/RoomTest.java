package ca.ulaval.glo4002.inn.domain.rooms;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.rooms.settings.Ambiance;
import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.Occupant;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RoomTest {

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
    private RoomNumber roomNumber;
    @Mock
    private Ambiance ambiance;

    private Room room;

    @BeforeEach
    public void setUp() {
        room = new Room(roomNumber, ambiance, A_ROOM_CAPACITY);
    }

    @Test
    public void whenRoomGetNumber_thenReturnRoomNumber() {
        RoomNumber gottenRoomNumber = room.getRoomNumber();

        assertEquals(roomNumber, gottenRoomNumber);
    }

    @Test
    public void whenRoomIsValidRoom_thenCheckRoomNumIsValid() {
        room.isValidRoom();

        verify(roomNumber).isValid();
    }

    @Test
    public void givenValidRoomNumber_whenIsValidRoom_thenCheckAmbianceIsValid() {
        when(roomNumber.isValid()).thenReturn(true);

        room.isValidRoom();

        verify(ambiance).isValid();
    }

    @Test
    public void givenAllAttributesValid_whenIsValidRoom_thenReturnTrue() {
        when(roomNumber.isValid()).thenReturn(true);
        when(ambiance.isValid()).thenReturn(true);

        boolean isValid = room.isValidRoom();

        assertTrue(isValid);
    }

    @Test
    public void givenUnvalidRoomNumber_whenRoomIsValidRoom_thenCheckRommNumIsValid() {
        when(roomNumber.isValid()).thenReturn(false);

        boolean isValid = room.isValidRoom();

        assertFalse(isValid);
    }

    @Test
    public void givenInvalidAmbiance_whenIsValidRoom_thenReturnFalse() {
        when(roomNumber.isValid()).thenReturn(true);
        when(ambiance.isValid()).thenReturn(false);

        boolean isValid = room.isValidRoom();

        assertFalse(isValid);
    }

    @Test
    public void givenInvalidRoomCapacity_whenIsValidRoom_thenReturnFalse() {
        Room room = new Room(roomNumber, ambiance, A_NEGATIVE_ROOM_CAPACITY);
        when(roomNumber.isValid()).thenReturn(true);
        when(ambiance.isValid()).thenReturn(true);

        boolean isValid = room.isValidRoom();

        assertFalse(isValid);
    }

    @Test
    void givenEmptyRoom_whenCheckingFreePlace_thenHasFreeSpace() {
        Room room = new Room(roomNumber, ambiance, A_ROOM_CAPACITY);

        assertTrue(room.hasFreePlace());
    }

    @Test
    void givenFullRoom_whenCheckingFreePlace_thenNoFreeSpace() {
        Room room = new Room(roomNumber, ambiance, TWO_PLACES);
        room.addOccupant(AN_OCCUPANT);
        room.addOccupant(ANOTHER_OCCUPANT);

        assertFalse(room.hasFreePlace());
    }

    @Test
    void whenOccupantIsAdded_thenOneLessPlaceIsFree() {
        Room room = new Room(roomNumber, ambiance, TWO_PLACES);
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
    void givenAnOccupantNotYetArrived_whenHasPresentOccupant_thenItIsFalse() {
        room.addOccupant(new Occupant(AN_EXISTENCE_NUMBER, A_TRAVELLER_NAME));

        boolean hasPresentOccupant = room.hasPresentOccupant();

        assertFalse(hasPresentOccupant);
    }

    @Test
    void givenAnArrivedAndANotYetArrivedOccupant_whenCountPresentOccupants_thenOnlyTheArrivedOneIsCounted() {
        room.addOccupant(new Occupant(AN_EXISTENCE_NUMBER, A_TRAVELLER_NAME));
        room.addOccupant(new Occupant(A_NOT_YET_ARRIVED_EXISTENCE_NUMBER, ANOTHER_TRAVELLER_NAME));
        room.checkIn(AN_EXISTENCE_NUMBER);

        int presentOccupants = room.countPresentOccupants();

        assertEquals(ONE_PRESENT_OCCUPANT, presentOccupants);
    }
}
