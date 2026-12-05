package ca.ulaval.glo4002.inn.domain.travellers.stays;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StayPeriodTest {

    private static final int FIRST_NIGHT = 5;
    private static final int LAST_NIGHT = 8;
    private static final int A_NIGHT_INSIDE = 6;

    private final StayPeriod period = new StayPeriod(FIRST_NIGHT, LAST_NIGHT);

    @Test
    void whenCheckingItsFirstNight_thenItStarts() {
        assertTrue(period.startsAt(FIRST_NIGHT));
    }

    @Test
    void whenCheckingAnotherNight_thenItDoesNotStart() {
        assertFalse(period.startsAt(A_NIGHT_INSIDE));
    }

    @Test
    void whenCheckingItsLastNight_thenItIsTheLastNight() {
        assertTrue(period.isLastNight(LAST_NIGHT));
    }

    @Test
    void whenCheckingAnotherNight_thenItIsNotTheLastNight() {
        assertFalse(period.isLastNight(A_NIGHT_INSIDE));
    }

    @Test
    void whenCheckingItsLastNight_thenItIsOver() {
        assertTrue(period.isOverBy(LAST_NIGHT));
    }

    @Test
    void whenCheckingTheNightBeforeItsLast_thenItIsNotOver() {
        assertFalse(period.isOverBy(LAST_NIGHT - 1));
    }

    @Test
    void whenCheckingItsBoundaries_thenItContainsThem() {
        assertTrue(period.contains(FIRST_NIGHT));
        assertTrue(period.contains(LAST_NIGHT));
    }

    @Test
    void whenCheckingNightsOutside_thenItDoesNotContainThem() {
        assertFalse(period.contains(FIRST_NIGHT - 1));
        assertFalse(period.contains(LAST_NIGHT + 1));
    }

    @Test
    void whenEndingEarly_thenKeepsFirstNightAndMovesLastNight() {
        assertEquals(new StayPeriod(FIRST_NIGHT, A_NIGHT_INSIDE), period.endingAt(A_NIGHT_INSIDE));
    }
}
