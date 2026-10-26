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

    private static final HomeDimension A_DIMENSION = HomeDimension.NOCTAMBULIE;
    private static final HomeDimension ANOTHER_DIMENTION = HomeDimension.SALARIA;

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
        assertNull(dimensionEntryRules.findEffectiveRulesByDimension(A_DIMENSION));
    }

    @Test
    void givenNoSubmissions_whenApplyingPendingRules_thenDefaultRulesBecomeEffective() {
        dimensionEntryRules.applyPendingRules();

        Lanes effectiveRules = dimensionEntryRules.findEffectiveRulesByDimension(A_DIMENSION);

        assertNotNull(effectiveRules);
    }

    @Test
    void givenSubmittedRules_whenGettingEffectiveRulesBeforeApplying_thenReturnsNull() {
        dimensionEntryRules.submitRules(A_DIMENSION, SOME_RULES);

        assertNull(dimensionEntryRules.findEffectiveRulesByDimension(A_DIMENSION));
    }

    @Test
    void givenPendingRules_whenApplyingThem_thenRulesBecomeEffective() {
        dimensionEntryRules.submitRules(A_DIMENSION, SOME_RULES);

        dimensionEntryRules.applyPendingRules();

        assertSame(SOME_RULES, dimensionEntryRules.findEffectiveRulesByDimension(A_DIMENSION));
    }

    @Test
    void givenMultipleSubmissions_whenApplying_thenLastSubmissionWins() {
        dimensionEntryRules.submitRules(A_DIMENSION, SOME_RULES);
        dimensionEntryRules.submitRules(A_DIMENSION, SOME_OTHER_RULES);

        dimensionEntryRules.applyPendingRules();

        assertSame(SOME_OTHER_RULES, dimensionEntryRules.findEffectiveRulesByDimension(A_DIMENSION));
    }

    @Test
    void givenEffectiveRules_whenSubmittingNewRules_thenOldRulesRemainEffective() {
        dimensionEntryRules.submitRules(A_DIMENSION, SOME_RULES);
        dimensionEntryRules.applyPendingRules();

        dimensionEntryRules.submitRules(A_DIMENSION, SOME_OTHER_RULES);

        assertSame(SOME_RULES, dimensionEntryRules.findEffectiveRulesByDimension(A_DIMENSION));
    }

    @Test
    void givenNewRules_whenApplying_thenPreviousRulesAreCompletelyReplaced() {
        dimensionEntryRules.submitRules(A_DIMENSION, createRules(4, "500.00"));
        dimensionEntryRules.applyPendingRules();

        dimensionEntryRules.submitRules(A_DIMENSION, createRules(6, "300.00"));
        dimensionEntryRules.applyPendingRules();

        EntryRules effectiveRules = dimensionEntryRules
                .findEffectiveRulesByDimension(A_DIMENSION)
                .get(LaneEntryType.PORTAL)
                .getEntryRules();

        assertEquals(6, effectiveRules.getEntryQuota());
        assertEquals(new BigDecimal("300.00"), effectiveRules.getCrossingFee());
    }

    @Test
    void givenDifferentDimensions_whenApplying_thenEachKeepsItsOwnRules() {
        Lanes aDimensionRules = createRules(4, "500.00");
        Lanes anotherDimensionRules = createRules(2, "100.00");

        dimensionEntryRules.submitRules(A_DIMENSION, aDimensionRules);
        dimensionEntryRules.submitRules(ANOTHER_DIMENTION, anotherDimensionRules);

        dimensionEntryRules.applyPendingRules();

        assertAll(
                () -> assertSame(aDimensionRules, dimensionEntryRules.findEffectiveRulesByDimension(A_DIMENSION)),
                () -> assertSame(anotherDimensionRules,
                        dimensionEntryRules.findEffectiveRulesByDimension(ANOTHER_DIMENTION)));
    }

    @Test
    void whenApplyingNewRulesForAnotherDimension_thenOtherDimensionRulesRemainUnchanged() {
        Lanes aDimentionRules = createRules(4, "500.00");

        dimensionEntryRules.submitRules(A_DIMENSION, aDimentionRules);
        dimensionEntryRules.applyPendingRules();

        dimensionEntryRules.submitRules(ANOTHER_DIMENTION, createRules(2, "100.00"));
        dimensionEntryRules.applyPendingRules();

        assertSame(aDimentionRules, dimensionEntryRules.findEffectiveRulesByDimension(A_DIMENSION));
    }

    @Test
    void givenEffectiveRules_whenApplyingWithoutNewSubmissions_thenRulesRemainUnchanged() {
        dimensionEntryRules.submitRules(A_DIMENSION, SOME_RULES);
        dimensionEntryRules.applyPendingRules();

        dimensionEntryRules.applyPendingRules();

        assertSame(SOME_RULES, dimensionEntryRules.findEffectiveRulesByDimension(A_DIMENSION));
    }

    @Test
    void givenEffectiveRules_whenGettingEffectiveRules_thenReturnsMapContainingRules() {
        dimensionEntryRules.submitRules(A_DIMENSION, SOME_RULES);
        dimensionEntryRules.applyPendingRules();

        assertSame(SOME_RULES, dimensionEntryRules.getEffectiveRules().get(A_DIMENSION));
    }

    private static Lanes createRules(int quota, String fee) {
        EntryRules entryRules = new EntryRules(quota, new BigDecimal(fee));
        Lane lane = new Lane(LaneEntryType.PORTAL, entryRules);

        Lanes lanes = new Lanes();
        lanes.putLanes(List.of(lane));

        return lanes;
    }
}
