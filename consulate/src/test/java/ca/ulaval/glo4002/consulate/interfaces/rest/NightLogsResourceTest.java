package ca.ulaval.glo4002.consulate.interfaces.rest;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.consulate.application.ConsulateService;
import ca.ulaval.glo4002.consulate.domain.Facts;
import ca.ulaval.glo4002.consulate.domain.NightLog;
import ca.ulaval.glo4002.consulate.interfaces.rest.dto.request.NightLogsRequest;
import ca.ulaval.glo4002.consulate.interfaces.rest.mappers.NightLogsMapper;
import jakarta.ws.rs.core.Response;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NightLogsResourceTest {

    private static final int ANY_NIGHT = 333;
    private static final NightLogsRequest A_NIGHT_LOG_REQUEST = new NightLogsRequest(ANY_NIGHT, List.of());
    private static final NightLog CORRESPONDING_NIGHT_LOG = new NightLog(ANY_NIGHT, new Facts());

    @Mock
    private ConsulateService service;
    @Mock
    private NightLogsMapper mapper;

    @InjectMocks
    private NightLogsResource resource;

    @Test
    void whenPostLogs_thenDelegatesToMapper() {
        resource.postLogs(A_NIGHT_LOG_REQUEST);

        verify(mapper).toDomain(A_NIGHT_LOG_REQUEST);
    }

    @Test
    void whenPostLogs_thenAddsNightLog() {
        when(mapper.toDomain(A_NIGHT_LOG_REQUEST)).thenReturn(CORRESPONDING_NIGHT_LOG);

        resource.postLogs(A_NIGHT_LOG_REQUEST);

        verify(service).addNightLog(CORRESPONDING_NIGHT_LOG);
    }

    @Test
    void whenPostLogs_thenReturnsAcceptedStatus() {
        Response response = resource.postLogs(A_NIGHT_LOG_REQUEST);

        assertEquals(Response.Status.ACCEPTED.getStatusCode(), response.getStatus());
    }
}
