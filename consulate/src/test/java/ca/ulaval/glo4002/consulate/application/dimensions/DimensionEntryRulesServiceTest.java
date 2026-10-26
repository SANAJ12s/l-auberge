package ca.ulaval.glo4002.consulate.application.dimensions;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.consulate.domain.Consulate;
import ca.ulaval.glo4002.consulate.domain.ConsulateRepository;
import ca.ulaval.glo4002.consulate.domain.dimensions.Dimension;
import ca.ulaval.glo4002.consulate.domain.dimensions.EntryRules;
import ca.ulaval.glo4002.consulate.domain.dimensions.NoEntryRulesException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DimensionEntryRulesServiceTest {

    private static final Dimension A_DIMENSION = Dimension.SALARIA;
    private static final EntryRules SOME_RULES = new EntryRules(4, new BigDecimal("500.00"));

    @Mock
    private ConsulateRepository repository;

    @Mock
    private Consulate consulate;

    @InjectMocks
    private DimensionEntryRulesService service;

    @Test
    void whenSubmittingRulesThenUpdatesAndSavesConsulate() {
        when(repository.getConsulate()).thenReturn(consulate);

        service.submitRules(A_DIMENSION, SOME_RULES);

        verify(consulate).submitEntryRules(A_DIMENSION, SOME_RULES);
        verify(repository).save(consulate);
    }

    @Test
    void givenEffectiveRulesWhenGettingThenReturnsThem() {
        when(repository.getConsulate()).thenReturn(consulate);
        when(consulate.getEffectiveEntryRules(A_DIMENSION)).thenReturn(SOME_RULES);

        assertSame(SOME_RULES, service.getEffectiveRules(A_DIMENSION));
    }

    @Test
    void givenNoEffectiveRulesWhenGettingThenPropagatesNoEntryRules() {
        when(repository.getConsulate()).thenReturn(consulate);
        when(consulate.getEffectiveEntryRules(A_DIMENSION)).thenThrow(new NoEntryRulesException(A_DIMENSION));

        assertThrows(NoEntryRulesException.class, () -> service.getEffectiveRules(A_DIMENSION));
    }
}
