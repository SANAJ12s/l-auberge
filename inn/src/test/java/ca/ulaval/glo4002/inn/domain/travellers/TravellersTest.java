package ca.ulaval.glo4002.inn.domain.travellers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TravellersTest {

    private static final ExistanceNumber UNUSED_EXISTANCE_NUMBER = new ExistanceNumber("EX-6769-P");

    @Mock
    Traveller traveller;

    @Mock
    ExistanceNumber existanceNumber;

    Travellers travellers;

    @BeforeEach
    void setUp() {
        travellers = new Travellers();
        when(traveller.getExistanceNumber()).thenReturn(existanceNumber);
    }

    @Test
    void whenCreateTraveller_thenGetsAddedToMap() {
        travellers.createTraveller(traveller);

        assertEquals(traveller, travellers.get(existanceNumber));
    }

    @Test
    void givenNoSuchTravellerInMap_whenFindTraveller_thenReturnsNull() {
        travellers.createTraveller(traveller);

        Traveller foundTraveller = travellers.findTraveller(UNUSED_EXISTANCE_NUMBER);

        assertEquals(null, foundTraveller);
    }

    @Test
    void givenTravellerInMap_whenFindTraveller_thenReturnsTraveller() {
        travellers.createTraveller(traveller);

        Traveller travellerFound = travellers.findTraveller(existanceNumber);

        assertEquals(traveller, travellerFound);
    }

    @Test
    void givenNoSuchTravellerInMap_whenFindOrCreateTraveller_thenGetsAddedToMap() {
        travellers.findOrCreateTraveller(traveller);

        Traveller travellerFound = travellers.findTraveller(existanceNumber);

        assertEquals(traveller, travellerFound);
    }

    @Test
    void givenNoSuchTravellerInMap_whenFindOrCreateTraveller_thenReturnsTraveller() {
        Traveller travellerFound = travellers.findOrCreateTraveller(traveller);

        assertEquals(traveller, travellerFound);
    }

    @Test
    void givenTravellerInMap_whenFindOrCreateTraveller_thenReturnsTraveller() {
        travellers.createTraveller(traveller);

        Traveller travellerFound = travellers.findOrCreateTraveller(traveller);

        assertEquals(traveller, travellerFound);
    }
}
