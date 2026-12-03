package ca.ulaval.glo4002.consulate.interfaces.rest;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.consulate.application.ConsulateService;
import ca.ulaval.glo4002.consulate.domain.dimensions.HomeDimension;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneEntryType;
import ca.ulaval.glo4002.consulate.domain.files.FileStatus;
import ca.ulaval.glo4002.consulate.domain.files.PassageFile;
import ca.ulaval.glo4002.consulate.domain.species.Quidam;
import ca.ulaval.glo4002.consulate.domain.species.Species;
import ca.ulaval.glo4002.consulate.interfaces.rest.dto.response.PassageFileResponse;
import ca.ulaval.glo4002.consulate.interfaces.rest.mappers.PassageFileMapper;
import jakarta.ws.rs.core.Response;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PassageFilesResourceTest {

    private static final String AN_EXISTENCE_NUMBER = "EX-01";
    private static final int A_VISIT = 5;
    private static final int A_MASS_KG = 75;
    private static final Species A_SPECIES = new Quidam();
    private static final int AN_OPENING_HEARING = 2;
    private static final PassageFile A_PASSAGE_FILE = new PassageFile(AN_EXISTENCE_NUMBER, A_VISIT,
            HomeDimension.SALARIA, A_MASS_KG, A_SPECIES, AN_OPENING_HEARING);
    private static final PassageFileResponse A_PASSAGE_FILE_RESPONSE = new PassageFileResponse(AN_EXISTENCE_NUMBER,
            A_VISIT, HomeDimension.SALARIA, "QUIDAM", LaneEntryType.PORTAL, A_MASS_KG, FileStatus.IN_STAY,
            AN_OPENING_HEARING, null, null);

    @Mock
    ConsulateService consulateService;

    @Mock
    PassageFileMapper mapper;

    @InjectMocks
    PassageFilesResource passageFilesResource;

    @Test
    void whenConsultingCurrentPassageFile_thenReturnsOkStatus() {
        Response response = passageFilesResource.consultCurrentPassageFile(AN_EXISTENCE_NUMBER);

        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
    }

    @Test
    void whenConsultingVisitPassageFile_thenReturnsOkStatus() {
        Response response = passageFilesResource.consultPassageFile(AN_EXISTENCE_NUMBER, A_VISIT);

        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
    }

    @Test
    void whenConsultingCurrentPassageFile_thenReturnsMappedCurrentFile() {
        when(consulateService.getCurrentPassageFile(AN_EXISTENCE_NUMBER)).thenReturn(A_PASSAGE_FILE);
        when(mapper.toResponse(A_PASSAGE_FILE)).thenReturn(A_PASSAGE_FILE_RESPONSE);

        Response response = passageFilesResource.consultCurrentPassageFile(AN_EXISTENCE_NUMBER);

        assertEquals(A_PASSAGE_FILE_RESPONSE, response.getEntity());
    }

    @Test
    void whenConsultingVisitPassageFile_thenReturnsMappedVisitFile() {
        when(consulateService.getVisitPassageFile(AN_EXISTENCE_NUMBER, A_VISIT)).thenReturn(A_PASSAGE_FILE);
        when(mapper.toResponse(A_PASSAGE_FILE)).thenReturn(A_PASSAGE_FILE_RESPONSE);

        Response response = passageFilesResource.consultPassageFile(AN_EXISTENCE_NUMBER, A_VISIT);

        assertEquals(A_PASSAGE_FILE_RESPONSE, response.getEntity());
    }
}
