package ca.ulaval.glo4002.inn.domain;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class InnTest {

    private Inn inn;

    @BeforeEach
    void setUp() {
        inn = new Inn();
    }

    @Test
    void givenNewInn_whenGetNight_thenNightNumber0() {
        Inn newInn = new Inn();

        Assertions.assertEquals(0, newInn.getCurrentNight());
    }

    @Test
    void whenExecuteNight_thenNightNumberIncrements() {
        int night1 = inn.executeNight();
        int night2 = inn.executeNight();

        Assertions.assertEquals(1, night1);
        Assertions.assertEquals(2, night2);
    }
}
