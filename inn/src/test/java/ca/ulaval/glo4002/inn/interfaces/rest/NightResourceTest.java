package ca.ulaval.glo4002.inn.interfaces.rest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.inn.application.InnService;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class NightResourceTest {

    private InnService service;
    private NightResource resource;

    @BeforeEach
    void setUp() {
        service = mock(InnService.class);
        resource = new NightResource(service);
    }

    @Test
    void whenExecuteNight_thenIncrementsNightByOne() {
        resource.executeNight();

        verify(service).executeNight();
    }
}
