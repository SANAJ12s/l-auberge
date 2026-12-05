package ca.ulaval.glo4002.inn.application;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.Inn;
import ca.ulaval.glo4002.inn.domain.InnRepository;
import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.actions.SubscribeAmenityAction;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.Amenity;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AmenityServiceTest {

    @Mock
    private InnRepository repository;
    @Mock
    private Inn inn;
    @Mock
    private Amenity amenity;
    @InjectMocks
    private AmenityService service;
    private SubscribeAmenityAction anAmenitySubscription;

    @BeforeEach
    void setUp() {
        when(repository.getInn()).thenReturn(inn);
        anAmenitySubscription = new SubscribeAmenityAction(new ExistenceNumber("EX-4417-Q"), amenity);
    }

    @Test
    void whenSubscribeAmenity_thenActionIsAddedToTheInn() {
        service.subscribeAmenity(anAmenitySubscription);

        verify(inn).addAmenityAction(anAmenitySubscription);
    }

    @Test
    void whenSubscribeAmenity_thenInnIsSaved() {
        service.subscribeAmenity(anAmenitySubscription);

        verify(repository).save(inn);
    }
}
