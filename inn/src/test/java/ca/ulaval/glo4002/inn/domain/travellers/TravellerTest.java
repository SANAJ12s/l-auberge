package ca.ulaval.glo4002.inn.domain.travellers;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.travellers.stays.Stay;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TravellerTest {

    private static final ExistanceNumber AN_EXISTANCE_NUMBER = new ExistanceNumber("EX-4417-Q");
    private static final TravellerName A_NAME = new TravellerName("Aliqua");
    private static final Species A_SPECIES = Species.QUIDAM;
    private static final TravellerMassKg A_MASS = new TravellerMassKg(100);
    private static final HomeDimension A_HOME_DIMENSION = HomeDimension.SALARIA;
    private static final int A_NIGHT = 6;

    @Mock
    private Stay stay;
    private Traveller traveller;

    @BeforeEach
    void setUp() {
        traveller = new Traveller(AN_EXISTANCE_NUMBER, A_NAME, A_SPECIES, A_MASS, A_HOME_DIMENSION);
    }

    @Test
    void whenAddStay_thenStayIsKept() {
        traveller.addStay(stay);

        assertEquals(List.of(stay), traveller.getStays());
    }

    @Test
    void givenBookedOrActiveStay_whenCheckingIfAlreadyStaying_thenReturnsTrue() {
        traveller.addStay(stay);
        when(stay.isActiveOrBooked()).thenReturn(true);

        assertTrue(traveller.hasAlreadyBookedAStay());
    }

    @Test
    void givenStayStartingTonight_whenFindingStayStartingTonight_thenThatStayIsFound() {
        traveller.addStay(stay);
        when(stay.startsAt(A_NIGHT)).thenReturn(true);

        assertSame(stay, traveller.findStayStartingAt(A_NIGHT));
    }

    @Test
    void givenNoStayStartingTonight_whenFindingStayStartingTonight_thenNothingIsFound() {
        traveller.addStay(stay);

        assertNull(traveller.findStayStartingAt(A_NIGHT));
    }

    @Test
    void givenStayEndingTonight_whenFindingStayEndingTonight_thenThatStayIsFound() {
        traveller.addStay(stay);
        when(stay.endsAt(A_NIGHT)).thenReturn(true);

        assertSame(stay, traveller.findStayEndingAt(A_NIGHT));
    }

    @Test
    void givenStaySpentTonight_whenFindingStaySpentTonight_thenThatStayIsFound() {
        traveller.addStay(stay);
        when(stay.hasSpentNight(A_NIGHT)).thenReturn(true);

        assertSame(stay, traveller.findStaySpentAt(A_NIGHT));
    }
}
