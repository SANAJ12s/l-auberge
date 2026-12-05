package ca.ulaval.glo4002.inn.domain.travellers.stays;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.inn.domain.rooms.RoomNumber;

import static org.junit.jupiter.api.Assertions.assertSame;

class StayHistoryTest {

    private static final Reservation A_RESERVATION = new Reservation(1, RoomPackage.COMFORT, 3, false);
    private static final RoomNumber A_ROOM_NUMBER = new RoomNumber(1);

    private StayHistory stayHistory;

    @BeforeEach
    void setUp() {
        stayHistory = new StayHistory();
    }

    @Test
    void givenACurrentStayFollowedByARefusedOne_whenFindCurrentOrLatest_thenTheCurrentStayIsFound() {
        Stay currentStay = Stay.booked(A_RESERVATION, A_ROOM_NUMBER);
        stayHistory.addStay(currentStay);
        stayHistory.addStay(Stay.refused(A_RESERVATION, StayRefusal.ALREADY_STAYING));

        Stay stay = stayHistory.findCurrentOrLatest();

        assertSame(currentStay, stay);
    }

    @Test
    void givenNoCurrentStay_whenFindCurrentOrLatest_thenTheLatestStayIsFound() {
        stayHistory.addStay(Stay.refused(A_RESERVATION, StayRefusal.NO_COMPATIBLE_ROOM));
        Stay latestStay = Stay.refused(A_RESERVATION, StayRefusal.NO_COMPATIBLE_ROOM);
        stayHistory.addStay(latestStay);

        Stay stay = stayHistory.findCurrentOrLatest();

        assertSame(latestStay, stay);
    }
}
