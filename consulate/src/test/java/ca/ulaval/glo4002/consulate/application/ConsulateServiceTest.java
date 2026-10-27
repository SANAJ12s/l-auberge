package ca.ulaval.glo4002.consulate.application;

import ca.ulaval.glo4002.consulate.domain.dimensions.EntryRules;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.consulate.domain.Consulate;
import ca.ulaval.glo4002.consulate.domain.ConsulateRepository;
import ca.ulaval.glo4002.consulate.domain.dimensions.Dimension;
import ca.ulaval.glo4002.consulate.domain.files.PassageFile;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConsulateServiceTest {

    private static final String AN_EXISTENCE_NUMBER = "EX-01";
    private static final int A_VISIT = 5;
    private static final PassageFile CORRESPONDING_PASSAGE_FILE = new PassageFile(AN_EXISTENCE_NUMBER, A_VISIT,
            Dimension.BOUCANIA, 100, 2);
    private static final int A_HEARING_NUMBER = 1;
    private static final Dimension A_DIMENSION = Dimension.BOUCANIA;
    private static final EntryRules A_RULE = new EntryRules(4, new BigDecimal("500.00"));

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
    void whenExecuteHearing_thenDelegatesToConsulate() {
        when(consulate.executeHearing()).thenReturn(A_HEARING_NUMBER);

        consulateService.executeHearing();

        verify(consulate).executeHearing();
    }

    @Test
    void whenExecuteHearing_thenSavesConsulate() {
        when(consulate.executeHearing()).thenReturn(A_HEARING_NUMBER);

        consulateService.executeHearing();

        verify(repository).save(consulate);
    }

    @Test
    void whenSubmitRules_thenDelegatesToConsulate() {
        when(repository.getConsulate()).thenReturn(consulate);

        consulateService.submitRules(A_DIMENSION, A_RULE);

        verify(consulate).submitEntryRules(A_DIMENSION, A_RULE);
    }

    @Test
    void whenSubmitRules_thenSavesConsulate() {
        when(repository.getConsulate()).thenReturn(consulate);

        consulateService.submitRules(A_DIMENSION, A_RULE);

        verify(repository).save(consulate);
    }

    @Test
    void whenGetEffectiveRules_thenDelegatesToConsulate() {
        when(repository.getConsulate()).thenReturn(consulate);
        when(consulate.getEffectiveEntryRules(A_DIMENSION)).thenReturn(A_RULE);

        EntryRules effectiveRules = consulateService.getEffectiveRules(A_DIMENSION);

        assertEquals(A_RULE, effectiveRules);
    }
}
