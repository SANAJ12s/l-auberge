package ca.ulaval.glo4002.consulate.application;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.consulate.domain.Consulate;
import ca.ulaval.glo4002.consulate.domain.ConsulateRepository;
import ca.ulaval.glo4002.consulate.domain.FactArchive;
import ca.ulaval.glo4002.consulate.domain.NightLog;
import ca.ulaval.glo4002.consulate.domain.dimensions.HomeDimension;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneStation;
import ca.ulaval.glo4002.consulate.domain.files.PassageFile;
import ca.ulaval.glo4002.consulate.domain.hearing.HearingReport;
import ca.ulaval.glo4002.consulate.domain.species.Quidam;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConsulateServiceTest {

    private static final String AN_EXISTENCE_NUMBER = "EX-01";
    private static final int A_VISIT = 5;
    private static final PassageFile CORRESPONDING_PASSAGE_FILE = new PassageFile(
            AN_EXISTENCE_NUMBER,
            A_VISIT,
            HomeDimension.BOUCANIA,
            100,
            new Quidam(),
            2);
    private static final HomeDimension A_DIMENSION = HomeDimension.BOUCANIA;
    private static final LaneStation SOME_RULES = new LaneStation();
    private static final int A_HEARING_NUMBER = 1;
    private static final HearingReport A_HEARING_REPORT = new HearingReport(A_HEARING_NUMBER, List.of(), List.of());
    private static final int A_NIGHT = 3;
    private static final NightLog A_NIGHT_LOG = new NightLog(A_NIGHT, new FactArchive());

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
    void whenGettingCurrentPassageFile_thenReturnsCurrentPassageFile() {
        when(consulate.getCurrentPassageFile(AN_EXISTENCE_NUMBER)).thenReturn(CORRESPONDING_PASSAGE_FILE);

        PassageFile returnedPassageFile = consulateService.getCurrentPassageFile(AN_EXISTENCE_NUMBER);

        assertEquals(CORRESPONDING_PASSAGE_FILE, returnedPassageFile);
    }

    @Test
    void whenGettingVisitPassageFile_thenReturnsThatVisit() {
        when(consulate.getVisitPassageFile(AN_EXISTENCE_NUMBER, A_VISIT)).thenReturn(CORRESPONDING_PASSAGE_FILE);

        PassageFile passageFile = consulateService.getVisitPassageFile(AN_EXISTENCE_NUMBER, A_VISIT);

        assertEquals(CORRESPONDING_PASSAGE_FILE, passageFile);
    }

    @Test
    void whenExecutingHearing_thenReturnsHearingNumber() {
        when(consulate.executeHearing()).thenReturn(A_HEARING_NUMBER);

        int hearingNumber = consulateService.executeHearing();

        assertEquals(A_HEARING_NUMBER, hearingNumber);
    }

    @Test
    void whenExecuteHearing_thenSavesConsulate() {
        when(consulate.executeHearing()).thenReturn(A_HEARING_NUMBER);

        consulateService.executeHearing();

        verify(repository).save(consulate);
    }

    @Test
    void whenGettingLastHearingReport_thenReturnsLastHearingReport() {
        when(consulate.getLastHearingReport()).thenReturn(A_HEARING_REPORT);

        HearingReport report = consulateService.getLastHearingReport();

        assertEquals(A_HEARING_REPORT, report);
    }

    @Test
    void whenAddingNightLog_thenConsulateReceivesIt() {
        consulateService.addNightLog(A_NIGHT_LOG);

        verify(consulate).addNightLog(A_NIGHT_LOG);
    }

    @Test
    void whenAddNightLog_thenSavesConsulate() {
        consulateService.addNightLog(A_NIGHT_LOG);

        verify(repository).save(consulate);
    }

    @Test
    void whenSubmittingRules_thenConsulateReceivesThem() {
        consulateService.submitRules(A_DIMENSION, SOME_RULES);

        verify(consulate).submitRules(A_DIMENSION, SOME_RULES);
    }

    @Test
    void whenSubmittingRules_thenSavesConsulate() {
        consulateService.submitRules(A_DIMENSION, SOME_RULES);

        verify(repository).save(consulate);
    }

    @Test
    void givenEffectiveRules_whenGettingEffectiveRules_thenReturnsThem() {
        when(consulate.getEffectiveRules()).thenReturn(Map.of(A_DIMENSION, SOME_RULES));

        assertSame(SOME_RULES, consulateService.getEffectiveRules().get(A_DIMENSION));
    }
}
