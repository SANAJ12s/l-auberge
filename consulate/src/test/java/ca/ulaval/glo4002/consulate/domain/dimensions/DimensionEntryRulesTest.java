package ca.ulaval.glo4002.consulate.domain.dimensions;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.EntryRules;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.Lane;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneEntryType;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.Lanes;

import static org.junit.jupiter.api.Assertions.*;

class DimensionEntryRulesTest {

    private static final HomeDimension SALARIA = HomeDimension.SALARIA;
    private static final HomeDimension NIMBE = HomeDimension.NIMBE;

    private static final Lanes SOME_RULES = createRules(4, "500.00");
    private static final Lanes SOME_OTHER_RULES = createRules(3, "600.00");

    private DimensionEntryRules dimensionEntryRules;

    @BeforeEach
    void setUp() {
        dimensionEntryRules = new DimensionEntryRules();
    }

    @Test
    void givenNoRules_whenGettingEffectiveRules_thenReturnsEmptyMap() {
        assertTrue(dimensionEntryRules.getEffectiveRules().isEmpty());
    }

    @Test
    void givenNoRules_whenFindingEffectiveRulesByDimension_thenReturnsNull() {
        assertNull(dimensionEntryRules.findEffectiveRulesByDimension(SALARIA));
    }

    @Test
    void givenNoSubmissions_whenApplyingPendingRules_thenDefaultRulesBecomeEffective() {
        dimensionEntryRules.applyPendingRules();

        Lanes effectiveRules = dimensionEntryRules.findEffectiveRulesByDimension(SALARIA);

        assertNotNull(effectiveRules);
    }

    @Test
    void givenSubmittedRules_whenGettingEffectiveRulesBeforeApplying_thenReturnsNull() {
        dimensionEntryRules.submitRules(SALARIA, SOME_RULES);

        assertNull(dimensionEntryRules.findEffectiveRulesByDimension(SALARIA));
    }

    @Test
    void givenPendingRules_whenApplyingThem_thenRulesBecomeEffective() {
        dimensionEntryRules.submitRules(SALARIA, SOME_RULES);

        dimensionEntryRules.applyPendingRules();

        assertSame(SOME_RULES, dimensionEntryRules.findEffectiveRulesByDimension(SALARIA));
    }

    @Test
    void givenMultipleSubmissions_whenApplying_thenLastSubmissionWins() {
        dimensionEntryRules.submitRules(SALARIA, SOME_RULES);
        dimensionEntryRules.submitRules(SALARIA, SOME_OTHER_RULES);

        dimensionEntryRules.applyPendingRules();

        assertSame(SOME_OTHER_RULES, dimensionEntryRules.findEffectiveRulesByDimension(SALARIA));
    }

    @Test
    void givenEffectiveRules_whenSubmittingNewRules_thenOldRulesRemainEffective() {
        dimensionEntryRules.submitRules(SALARIA, SOME_RULES);
        dimensionEntryRules.applyPendingRules();

        dimensionEntryRules.submitRules(SALARIA, SOME_OTHER_RULES);

        assertSame(SOME_RULES, dimensionEntryRules.findEffectiveRulesByDimension(SALARIA));
    }

    @Test
    void givenNewRules_whenApplying_thenPreviousRulesAreCompletelyReplaced() {
        dimensionEntryRules.submitRules(SALARIA, createRules(4, "500.00"));
        dimensionEntryRules.applyPendingRules();

        dimensionEntryRules.submitRules(SALARIA, createRules(6, "300.00"));
        dimensionEntryRules.applyPendingRules();

        EntryRules effectiveRules = dimensionEntryRules
                .findEffectiveRulesByDimension(SALARIA)
                .get(LaneEntryType.PORTAL)
                .getEntryRules();

        assertEquals(6, effectiveRules.getEntryQuota());
        assertEquals(new BigDecimal("300.00"), effectiveRules.getCrossingFee());
    }

    @Test
    void givenDifferentDimensions_whenApplying_thenEachKeepsItsOwnRules() {
        Lanes salariaRules = createRules(4, "500.00");
        Lanes nimbeRules = createRules(2, "100.00");

        dimensionEntryRules.submitRules(SALARIA, salariaRules);
        dimensionEntryRules.submitRules(NIMBE, nimbeRules);

        dimensionEntryRules.applyPendingRules();

        assertAll(
                () -> assertSame(salariaRules, dimensionEntryRules.findEffectiveRulesByDimension(SALARIA)),
                () -> assertSame(nimbeRules, dimensionEntryRules.findEffectiveRulesByDimension(NIMBE)));
    }

    @Test
    void whenApplyingNewRulesForAnotherDimension_thenOtherDimensionRulesRemainUnchanged() {
        Lanes salariaRules = createRules(4, "500.00");

        dimensionEntryRules.submitRules(SALARIA, salariaRules);
        dimensionEntryRules.applyPendingRules();

        dimensionEntryRules.submitRules(NIMBE, createRules(2, "100.00"));
        dimensionEntryRules.applyPendingRules();

        assertSame(salariaRules, dimensionEntryRules.findEffectiveRulesByDimension(SALARIA));
    }

    @Test
    void givenEffectiveRules_whenApplyingWithoutNewSubmissions_thenRulesRemainUnchanged() {
        dimensionEntryRules.submitRules(SALARIA, SOME_RULES);
        dimensionEntryRules.applyPendingRules();

        dimensionEntryRules.applyPendingRules();

        assertSame(SOME_RULES, dimensionEntryRules.findEffectiveRulesByDimension(SALARIA));
    }

    @Test
    void givenEffectiveRules_whenGettingEffectiveRules_thenReturnsMapContainingRules() {
        dimensionEntryRules.submitRules(SALARIA, SOME_RULES);
        dimensionEntryRules.applyPendingRules();

        assertSame(SOME_RULES, dimensionEntryRules.getEffectiveRules().get(SALARIA));
    }

    private static Lanes createRules(int quota, String fee) {
        EntryRules entryRules = new EntryRules(quota, new BigDecimal(fee));
        Lane lane = new Lane(LaneEntryType.PORTAL, entryRules);

        Lanes lanes = new Lanes();
        lanes.putLanes(List.of(lane));

        return lanes;
    }
}
