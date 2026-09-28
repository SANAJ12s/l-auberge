package ca.ulaval.glo4002.inn.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class NightNumberTest {

    private static final int A_NIGHT = 4;

    @Test
    void whenFirst_thenNight0() {
        assertEquals(new NightNumber(0), NightNumber.first());
    }

    @Test
    void whenNext_thenReturnsFollowingNight() {
        NightNumber night = new NightNumber(A_NIGHT);

        assertEquals(new NightNumber(A_NIGHT + 1), night.next());
    }

    @Test
    void givenNegativeValue_whenCreate_thenThrows() {
        assertThrows(IllegalArgumentException.class, () -> new NightNumber(-1));
    }
}
