package ca.ulaval.glo4002.inn.interfaces.rest.mappers;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.actions.SubscribeAmenityAction;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.Amenity;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.AmenityFactory;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.request.AmenityRequest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AmenityMapperTest {

    private static final String AN_EXISTENCE_NUMBER = "EX-4417-Q";
    private static final String AN_AMENITY_NAME = "CHOSEN_DIET";
    private static final String A_DIET_NAME = "MEAT";
    private static final AmenityRequest AN_AMENITY_REQUEST = new AmenityRequest(AN_AMENITY_NAME, A_DIET_NAME);

    @Mock
    private AmenityFactory amenityFactory;
    @Mock
    private Amenity amenity;
    @InjectMocks
    private AmenityMapper mapper;

    @Test
    void whenToAction_thenActionCarriesTheAmenityOfTheFactory() {
        when(amenityFactory.createAmenity(AN_AMENITY_NAME, A_DIET_NAME)).thenReturn(amenity);

        SubscribeAmenityAction action = mapper.toAction(AN_EXISTENCE_NUMBER, AN_AMENITY_REQUEST);

        assertSame(amenity, action.amenity());
    }

    @Test
    void whenToAction_thenActionCarriesTheExistenceNumber() {
        SubscribeAmenityAction action = mapper.toAction(AN_EXISTENCE_NUMBER, AN_AMENITY_REQUEST);

        assertEquals(new ExistenceNumber(AN_EXISTENCE_NUMBER), action.existenceNumber());
    }
}
