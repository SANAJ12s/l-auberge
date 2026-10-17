package ca.ulaval.glo4002.consulate.domain.dimensions;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class DimensionEntryRulesTest {

    private static final Dimension SALARIA = Dimension.SALARIA;
    private static final Dimension NIMBE = Dimension.NIMBE;

    private DimensionEntryRules dimensionEntryRules;

    @BeforeEach
    void setUp() {
        dimensionEntryRules = new DimensionEntryRules();
    }

    @Test
    void givenNoRulesWhenGettingEffectiveRulesThenReturnsEmpty() {
        Optional<EntryRules> result =
                dimensionEntryRules.getEffectiveRules(SALARIA);

        assertTrue(result.isEmpty());
    }

    @Test
    void givenSubmittedRulesWhenGettingEffectiveRulesBeforeHearingThenReturnsEmpty() {
        EntryRules rules = createRules(4, "500.00");

        dimensionEntryRules.submitRules(SALARIA, rules);

        assertTrue(dimensionEntryRules.getEffectiveRules(SALARIA).isEmpty());
    }

    @Test
    void givenPendingRulesWhenApplyingThemThenRulesBecomeEffective() {
        EntryRules rules = createRules(4, "500.00");
        dimensionEntryRules.submitRules(SALARIA, rules);

        dimensionEntryRules.applyPendingRules();

        assertSame(
                rules,
                dimensionEntryRules.getEffectiveRules(SALARIA).orElseThrow()
        );
    }

    @Test
    void givenMultipleSubmissionsWhenApplyingThenLastSubmissionWins() {
        EntryRules firstRules = createRules(4, "500.00");
        EntryRules lastRules = createRules(6, "300.00");

        dimensionEntryRules.submitRules(SALARIA, firstRules);
        dimensionEntryRules.submitRules(SALARIA, lastRules);

        dimensionEntryRules.applyPendingRules();

        assertSame(
                lastRules,
                dimensionEntryRules.getEffectiveRules(SALARIA).orElseThrow()
        );
    }

    @Test
    void givenEffectiveRulesWhenSubmittingNewRulesThenOldRulesRemainEffective() {
        EntryRules initialRules = createRules(4, "500.00");
        EntryRules newRules = createRules(6, "300.00");

        dimensionEntryRules.submitRules(SALARIA, initialRules);
        dimensionEntryRules.applyPendingRules();

        dimensionEntryRules.submitRules(SALARIA, newRules);

        assertSame(
                initialRules,
                dimensionEntryRules.getEffectiveRules(SALARIA).orElseThrow()
        );
    }

    @Test
    void givenNewRulesWhenApplyingThenPreviousRulesAreCompletelyReplaced() {
        dimensionEntryRules.submitRules(
                SALARIA, createRules(4, "500.00"));
        dimensionEntryRules.applyPendingRules();

        EntryRules newRules = createRules(6, "300.00");
        dimensionEntryRules.submitRules(SALARIA, newRules);

        dimensionEntryRules.applyPendingRules();

        EntryRules effectiveRules =
                dimensionEntryRules.getEffectiveRules(SALARIA).orElseThrow();

        assertEquals(6, effectiveRules.getEntryQuota());
        assertEquals(new BigDecimal("300.00"), effectiveRules.getCrossingFee());
    }

    @Test
    void givenDifferentDimensionsWhenApplyingThenEachKeepsItsOwnRules() {
        EntryRules salariaRules = createRules(4, "500.00");
        EntryRules nimbeRules = createRules(2, "100.00");

        dimensionEntryRules.submitRules(SALARIA, salariaRules);
        dimensionEntryRules.submitRules(NIMBE, nimbeRules);

        dimensionEntryRules.applyPendingRules();

        assertAll(
                () -> assertSame(
                        salariaRules,
                        dimensionEntryRules.getEffectiveRules(SALARIA).orElseThrow()
                ),
                () -> assertSame(
                        nimbeRules,
                        dimensionEntryRules.getEffectiveRules(NIMBE).orElseThrow()
                )
        );
    }

    @Test
    void givenEffectiveRulesWhenApplyingWithoutNewSubmissionsThenRulesRemainUnchanged() {
        EntryRules rules = createRules(4, "500.00");

        dimensionEntryRules.submitRules(SALARIA, rules);
        dimensionEntryRules.applyPendingRules();

        dimensionEntryRules.applyPendingRules();

        assertSame(
                rules,
                dimensionEntryRules.getEffectiveRules(SALARIA).orElseThrow()
        );
    }

    private EntryRules createRules(int quota, String fee) {
        return new EntryRules(quota, new BigDecimal(fee));
    }
}