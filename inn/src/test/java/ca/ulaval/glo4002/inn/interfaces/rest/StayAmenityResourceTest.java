package ca.ulaval.glo4002.inn.interfaces.rest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.application.AmenityService;
import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.actions.SubscribeAmenityAction;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.Amenity;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.request.AmenityRequest;
import ca.ulaval.glo4002.inn.interfaces.rest.mappers.AmenityMapper;
import jakarta.ws.rs.core.Response;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StayAmenityResourceTest {

    private static final String AN_EXISTENCE_NUMBER = "EX-4417-Q";
    private static final AmenityRequest AN_AMENITY_REQUEST = new AmenityRequest("SET_MENU", null);

    @Mock
    private AmenityService amenityService;
    @Mock
    private AmenityMapper amenityMapper;
    @Mock
    private Amenity amenity;
    @InjectMocks
    private StayAmenityResource stayAmenityResource;
    private SubscribeAmenityAction anAmenitySubscription;

    @BeforeEach
    void setUp() {
        anAmenitySubscription = new SubscribeAmenityAction(new ExistenceNumber(AN_EXISTENCE_NUMBER), amenity);
        when(amenityMapper.toAction(AN_EXISTENCE_NUMBER, AN_AMENITY_REQUEST)).thenReturn(anAmenitySubscription);
    }

    @Test
    void whenSubscribeAmenity_thenRespondsAccepted() {
        Response response = stayAmenityResource.subscribeAmenity(AN_EXISTENCE_NUMBER, AN_AMENITY_REQUEST);

        assertEquals(Response.Status.ACCEPTED.getStatusCode(), response.getStatus());
    }

    @Test
    void whenSubscribeAmenity_thenServiceReceivesTheMappedAction() {
        stayAmenityResource.subscribeAmenity(AN_EXISTENCE_NUMBER, AN_AMENITY_REQUEST);

        verify(amenityService).subscribeAmenity(anAmenitySubscription);
    }
}
