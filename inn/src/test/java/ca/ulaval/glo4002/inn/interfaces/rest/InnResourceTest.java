package ca.ulaval.glo4002.inn.interfaces.rest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.inn.application.InnService;
import ca.ulaval.glo4002.inn.application.dto.InnStateDto;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.InnStateResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class InnResourceTest {

    private static final int A_NIGHT = 5;

    private InnService service;
    private InnResource resource;

    @BeforeEach
    void setUp() {
        service = mock(InnService.class);
        resource = new InnResource(service);
    }

    @Test
    void whenGetInnState_thenReturnsCurrentNight() {
        when(service.getInnState()).thenReturn(new InnStateDto(A_NIGHT));

        InnStateResponse response = resource.getInnState();

        assertEquals(A_NIGHT, response.currentNight);
    }
}
