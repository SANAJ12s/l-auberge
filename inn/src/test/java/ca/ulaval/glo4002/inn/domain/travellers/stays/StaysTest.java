package ca.ulaval.glo4002.inn.domain.travellers.stays;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import static org.junit.jupiter.api.Assertions.*;

class StaysTest {

    @Mock
    Stay stay1;

    @Mock
    Stay stay2;

    private Stays stays;

    @BeforeEach
    void setUp() {
        stays = new Stays();
    }

    @Test
    void whenAddStay_thenStayIsAdded() {
        stays.add(stay1);

        assertEquals(stay1, stays.getFirst());
    }

    @Test
    void givenMultipleStays_whenAddStay_thenStayIsAddedInOrderOfExecution() {
        stays.add(stay1);
        stays.add(stay2);

        assertEquals(stay1, stays.getFirst());
        assertEquals(stay2, stays.getLast());
    }
}
