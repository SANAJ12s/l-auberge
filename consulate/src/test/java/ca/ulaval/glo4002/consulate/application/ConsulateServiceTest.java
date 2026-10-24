package ca.ulaval.glo4002.consulate.application;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.consulate.domain.Consulate;
import ca.ulaval.glo4002.consulate.domain.ConsulateRepository;
import ca.ulaval.glo4002.consulate.domain.Facts;
import ca.ulaval.glo4002.consulate.domain.HomeDimension;
import ca.ulaval.glo4002.consulate.domain.NightLog;
import ca.ulaval.glo4002.consulate.domain.files.PassageFile;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConsulateServiceTest {

    private static final String AN_EXISTENCE_NUMBER = "EX-01";
    private static final int A_VISIT = 5;
    private static final PassageFile CORRESPONDING_PASSAGE_FILE = new PassageFile(AN_EXISTENCE_NUMBER, A_VISIT,
            HomeDimension.BOUCANIA, 100, 2);
    private static final int A_NIGHT = 3;
    private static final NightLog A_NIGHT_LOG = new NightLog(A_NIGHT, new Facts());

    @Mock
    private ConsulateRepository repository;
    @Mock
    private Consulate consulate;
    @InjectMocks
    private ConsulateService consulateService;

    @BeforeEach
    void setUp() {
        when(repository.getConsulate()).thenReturn(consulate);
    }

    @Test
    void whenGetCurrentPassageFile_thenDelegatesToConsulate() {
        consulateService.getCurrentPassageFile(AN_EXISTENCE_NUMBER);

        verify(consulate).getCurrentPassageFile(AN_EXISTENCE_NUMBER);
    }

    @Test
    void whenGetCurrentPassageFile_thenReturnsCurrentPassageFile() {
        when(consulate.getCurrentPassageFile(AN_EXISTENCE_NUMBER)).thenReturn(CORRESPONDING_PASSAGE_FILE);

        PassageFile returnedPassageFile = consulateService.getCurrentPassageFile(AN_EXISTENCE_NUMBER);

        assertEquals(CORRESPONDING_PASSAGE_FILE, returnedPassageFile);
    }

    @Test
    void whenGetVisitPassageFile_thenDelegatesToConsulate() {
        consulateService.getVisitPassageFile(AN_EXISTENCE_NUMBER, A_VISIT);

        verify(consulate).getVisitPassageFile(AN_EXISTENCE_NUMBER, A_VISIT);
    }

    @Test
    void whenGetVisitPassageFile_thenReturnPassageFile() {
        when(consulate.getVisitPassageFile(AN_EXISTENCE_NUMBER, A_VISIT)).thenReturn(CORRESPONDING_PASSAGE_FILE);

        PassageFile passageFile = consulateService.getVisitPassageFile(AN_EXISTENCE_NUMBER, A_VISIT);

        assertEquals(CORRESPONDING_PASSAGE_FILE, passageFile);
    }

    @Test
    void whenAddNightLog_thenDelegatesToConsulate() {
        consulateService.addNightLog(A_NIGHT_LOG);

        verify(consulate).addNightLog(A_NIGHT_LOG);
    }

    @Test
    void whenAddNightLog_thenSavesConsulate() {
        consulateService.addNightLog(A_NIGHT_LOG);

        verify(repository).save(consulate);
    }
}
