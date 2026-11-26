package ca.ulaval.glo4002.inn.domain.travellers.actions;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.Inn;
import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.Amenity;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class SubscribeAmenityActionTest {

    private static final ExistenceNumber AN_EXISTENCE_NUMBER = new ExistenceNumber("EX-4417-Q");

    @Mock
    private Amenity amenity;
    @Mock
    private Inn inn;

    @Test
    void whenExecute_thenInnSubscribesTheAmenityForTheTraveller() {
        SubscribeAmenityAction action = new SubscribeAmenityAction(AN_EXISTENCE_NUMBER, amenity);

        action.execute(inn);

        verify(inn).subscribeAmenity(AN_EXISTENCE_NUMBER, amenity);
    }
}
