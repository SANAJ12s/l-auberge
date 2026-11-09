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
        stays.addStay(stay1);

        assertEquals(stay1, stays.getAllStays().getFirst());
    }

    @Test
    void givenMultipleStays_whenAddStay_thenStayIsAddedInOrderOfExecution() {
        stays.addStay(stay1);
        stays.addStay(stay2);

        assertEquals(stay1, stays.getAllStays().getFirst());
        assertEquals(stay2, stays.getAllStays().getLast());
    }
}
