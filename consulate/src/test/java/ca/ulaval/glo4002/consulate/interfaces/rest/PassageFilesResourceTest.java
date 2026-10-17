package ca.ulaval.glo4002.consulate.interfaces.rest;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.consulate.application.ConsulateService;
import ca.ulaval.glo4002.consulate.interfaces.rest.mappers.PassageFileMapper;
import jakarta.ws.rs.core.Response;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class PassageFilesResourceTest {

    private static final String AN_EXISTENCE_NUMBER = "EX-01";
    private static final int A_VISIT = 5;

    @Mock
    ConsulateService consulateService;

    @Mock
    PassageFileMapper mapper;

    @InjectMocks
    PassageFilesResource passageFilesResource;

    @Test
    void whenConsultCurrentPassageFile_thenDelegatesToConsulateService() {
        passageFilesResource.consultCurrentPassageFile(AN_EXISTENCE_NUMBER);

        verify(consulateService).getCurrentPassageFile(AN_EXISTENCE_NUMBER);
    }

    @Test
    void whenConsultCurrentPassageFile_thenReturnOKStatusResponse() {
        Response response = passageFilesResource.consultCurrentPassageFile(AN_EXISTENCE_NUMBER);

        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
    }

    @Test
    void whenConsultPassageFile_thenDelegatesToConsulateService() {
        passageFilesResource.consultPassageFile(AN_EXISTENCE_NUMBER, A_VISIT);

        verify(consulateService).getVisitPassageFile(AN_EXISTENCE_NUMBER, A_VISIT);
    }

    @Test
    void getWhenConsultPassageFile_thenReturnOKStatus() {
        Response response = passageFilesResource.consultPassageFile(AN_EXISTENCE_NUMBER, A_VISIT);

        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
    }
}
