package ca.ulaval.glo4002.inn.domain.travellers.actions;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.ActionContext;
import ca.ulaval.glo4002.inn.domain.travellers.Traveller;
import ca.ulaval.glo4002.inn.domain.travellers.Travellers;
import ca.ulaval.glo4002.inn.domain.travellers.stays.Stay;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TravellerConfigurationTest {

    @Mock
    ActionContext actionContext;

    @Mock
    private Travellers travellers;

    @Mock
    private Stay stay;

    @Mock
    private Traveller traveller;

    private TravellerConfiguration travellerConfiguration;

    @BeforeEach
    void setUp() {
        travellerConfiguration = new TravellerConfiguration(traveller, stay);
    }

    @Test
    void whenExecute_thenAddsStayToTraveller() {
        when(actionContext.travellers()).thenReturn(travellers);
        when(travellers.findOrCreateTraveller(traveller)).thenReturn(traveller);

        travellerConfiguration.execute(actionContext);

        verify(traveller).addStay(stay);
    }
}
