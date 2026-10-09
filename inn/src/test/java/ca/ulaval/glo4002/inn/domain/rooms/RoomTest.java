package ca.ulaval.glo4002.inn.domain.rooms;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.rooms.settings.Ambiance;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RoomTest {

    @Mock
    private RoomNumber roomNumber;
    @Mock
    private Ambiance ambiance;
    @Mock
    private RoomCapacity roomCapacity;

    private Room room;

    @BeforeEach
    public void setUp() {
        room = new Room(roomNumber, ambiance, roomCapacity);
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
    public void givenValidRoomNumberAndAmbiance_whenIsValidRoom_thenCheckRoomCapacityIsValid() {
        when(roomNumber.isValid()).thenReturn(true);
        when(ambiance.isValid()).thenReturn(true);

        room.isValidRoom();

        verify(roomCapacity).isValid();
    }

    @Test
    public void givenAllAttributesValid_whenIsValidRoom_thenReturnTrue() {
        when(roomNumber.isValid()).thenReturn(true);
        when(ambiance.isValid()).thenReturn(true);
        when(roomCapacity.isValid()).thenReturn(true);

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
        when(roomNumber.isValid()).thenReturn(true);
        when(ambiance.isValid()).thenReturn(true);
        when(roomCapacity.isValid()).thenReturn(false);

        boolean isValid = room.isValidRoom();

        assertFalse(isValid);
    }

}
