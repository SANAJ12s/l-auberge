package ca.ulaval.glo4002.consulate.application.dimensions;

import java.math.BigDecimal;
import java.util.ArrayList;

import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.Lane;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.Lanes;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.consulate.domain.dimensions.Dimension;
import ca.ulaval.glo4002.consulate.domain.dimensions.DimensionEntryRules;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.EntryRules;
import ca.ulaval.glo4002.consulate.domain.dimensions.NoEntryRulesException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DimensionEntryRulesServiceTest {

    private static final Dimension A_DIMENSION = Dimension.SALARIA;
    private static final Lanes SOME_RULES = new Lanes(new ArrayList<>());

    @Mock
    private DimensionEntryRules dimensionEntryRules;

    @InjectMocks
    private DimensionEntryRulesService service;

    @Test
    void whenSubmittingRulesThenDelegatesToDimensionEntryRules() {
        service.submitRules(A_DIMENSION, SOME_RULES);

        verify(dimensionEntryRules).submitRules(A_DIMENSION, SOME_RULES);
    }

    @Test
    void givenEffectiveRulesWhenGettingThenReturnsThem() {
        when(dimensionEntryRules.getEffectiveRules(A_DIMENSION)).thenReturn(SOME_RULES);

        assertSame(SOME_RULES, service.getEffectiveRules(A_DIMENSION));
    }

    @Test
    void givenNoEffectiveRulesWhenGettingThenPropagatesNoEntryRules() {
        when(dimensionEntryRules.getEffectiveRules(A_DIMENSION)).thenThrow(new NoEntryRulesException(A_DIMENSION));

        assertThrows(NoEntryRulesException.class, () -> service.getEffectiveRules(A_DIMENSION));
    }

    @Test
    void whenApplyingPendingRulesThenDelegatesToDimensionEntryRules() {
        service.applyPendingRules();

        verify(dimensionEntryRules).applyPendingRules();
    }
}
