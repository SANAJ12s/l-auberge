package ca.ulaval.glo4002.inn.domain.travellers.stays;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.Piece;
import ca.ulaval.glo4002.inn.domain.rooms.Room;
import ca.ulaval.glo4002.inn.domain.rooms.RoomNumber;
import ca.ulaval.glo4002.inn.domain.rooms.settings.RoomPackage;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StayTest {

    private static final RoomPackage A_ROOM_PACKAGE = RoomPackage.ROYAL;
    private static final StayDuration A_STAY_DURATION = new StayDuration(55);
    private static final Piece AN_AMOUNT = new Piece(225);

    private static final RoomNumber A_ROOM_NUMBER = new RoomNumber(1);
    private static final int A_RESERVED_AT_NIGHT = 4;

    @Mock
    Room room;

    @InjectMocks
    Stay stay;


    @Test
    void whenAddNightlyFeeToBilledAmount_thenAddsNightlyFeeToBilledAmount() {
        stay.setTotalBilledAmount(AN_AMOUNT);

        stay.addNightlyFeeToBilledAmount();

        Piece expectedNightlyFee = AN_AMOUNT.add(RoomPackage.ROYAL.getPiecesPerNight());
        assertEquals(expectedNightlyFee.getAmount(), stay.getTotalBilledAmount().getAmount());
    }
}
