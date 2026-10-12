package ca.ulaval.glo4002.inn.domain.travellers;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.travellers.stays.Stay;
import ca.ulaval.glo4002.inn.domain.travellers.stays.Stays;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class TravellerTest {

    @Mock
    Stays stays;
    @Mock
    Stay stay;

    @InjectMocks
    Traveller traveller;

    @Test
    void whenAddStay_thenAddsStay() {
        traveller.addStay(stay);

        verify(stays).addStay(stay);
    }
}
