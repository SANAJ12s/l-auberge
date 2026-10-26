package ca.ulaval.glo4002.consulate.domain.dimensions;

import java.math.BigDecimal;

import ca.ulaval.glo4002.consulate.domain.Piece;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DimensionEntryRulesTest {

    private static final Dimension SALARIA = Dimension.SALARIA;
    private static final Dimension NIMBE = Dimension.NIMBE;
    private static final EntryRules SOME_RULES = createRules(4, "500.00");
    private static final EntryRules SOME_OTHER_RULES = createRules(3, "600.00");

    private DimensionEntryRules dimensionEntryRules;

    @BeforeEach
    void setUp() {
        dimensionEntryRules = new DimensionEntryRules();
    }

    @Test
    void givenNoRules_whenGettingEffectiveRules_thenThrowsNoEntryRules() {
        NoEntryRulesException exception = assertThrows(
                NoEntryRulesException.class,
                () -> dimensionEntryRules.getEffectiveRules(SALARIA));

        assertEquals("dimension SALARIA has no entry rules in effect", exception.getMessage());
    }

    @Test
    void givenNoRules_whenFindingEffectiveRules_thenReturnsEmpty() {
        assertTrue(dimensionEntryRules.findEffectiveRules(SALARIA).isEmpty());
    }

    @Test
    void givenNoSubmissions_whenApplyingPendingRules_thenNoRulesBecomeEffective() {
        assertDoesNotThrow(() -> dimensionEntryRules.applyPendingRules());

        assertTrue(dimensionEntryRules.findEffectiveRules(SALARIA).isEmpty());
    }

    @Test
    void givenSubmittedRules_whenGettingEffectiveRulesBeforeHearing_thenThrowsNoEntryRules() {
        dimensionEntryRules.submitRules(SALARIA, SOME_RULES);

        assertThrows(
                NoEntryRulesException.class,
                () -> dimensionEntryRules.getEffectiveRules(SALARIA));
    }

    @Test
    void givenPendingRules_whenApplyingThem_thenRulesBecomeEffective() {
        dimensionEntryRules.submitRules(SALARIA, SOME_RULES);

        dimensionEntryRules.applyPendingRules();

        assertSame(rules, dimensionEntryRules.getEffectiveRules(SALARIA));
    }

    @Test
    void givenMultipleSubmissions_whenApplying_thenLastSubmissionWins() {
        dimensionEntryRules.submitRules(SALARIA, SOME_RULES);
        dimensionEntryRules.submitRules(SALARIA, SOME_OTHER_RULES);

        dimensionEntryRules.applyPendingRules();

        assertSame(SOME_OTHER_RULES, dimensionEntryRules.getEffectiveRules(SALARIA));
    }

    @Test
    void givenEffectiveRules_whenSubmittingNewRules_thenOldRulesRemainEffective() {

        dimensionEntryRules.submitRules(SALARIA, SOME_RULES);
        dimensionEntryRules.applyPendingRules();

        dimensionEntryRules.submitRules(SALARIA, SOME_OTHER_RULES);

        assertSame(SOME_RULES, dimensionEntryRules.getEffectiveRules(SALARIA));
    }

    @Test
    void givenNewRules_whenApplying_thenPreviousRulesAreCompletelyReplaced() {
        dimensionEntryRules.submitRules(SALARIA, createRules(4, "500.00"));
        dimensionEntryRules.applyPendingRules();

        dimensionEntryRules.submitRules(SALARIA, createRules(6, "300.00"));
        dimensionEntryRules.applyPendingRules();

        EntryRules effectiveRules = dimensionEntryRules.getEffectiveRules(SALARIA);

        assertEquals(6, effectiveRules.getEntryQuota());
        assertEquals(new BigDecimal("300.00"), effectiveRules.getCrossingFee());
    }

    @Test
    void givenDifferentDimensions_whenApplying_thenEachKeepsItsOwnRules() {
        EntryRules salariaRules = createRules(4, "500.00");
        EntryRules nimbeRules = createRules(2, "100.00");

        dimensionEntryRules.submitRules(SALARIA, salariaRules);
        dimensionEntryRules.submitRules(NIMBE, nimbeRules);

        dimensionEntryRules.applyPendingRules();

        assertAll(
                () -> assertSame(salariaRules, dimensionEntryRules.getEffectiveRules(SALARIA)),
                () -> assertSame(nimbeRules, dimensionEntryRules.getEffectiveRules(NIMBE)));
    }

    @Test
    void whenApplyingNewRulesForAnotherDimension_thenOtherDimensionRulesRemainUnchanged() {
        EntryRules salariaRules = createRules(4, "500.00");
        dimensionEntryRules.submitRules(SALARIA, salariaRules);
        dimensionEntryRules.applyPendingRules();

        dimensionEntryRules.submitRules(NIMBE, createRules(2, "100.00"));
        dimensionEntryRules.applyPendingRules();

        assertSame(salariaRules, dimensionEntryRules.getEffectiveRules(SALARIA));
    }

    @Test
    void givenEffectiveRules_whenApplyingWithoutNewSubmissions_thenRulesRemainUnchanged() {
        dimensionEntryRules.submitRules(SALARIA, SOME_RULES);
        dimensionEntryRules.applyPendingRules();

        dimensionEntryRules.applyPendingRules();

        assertSame(SOME_RULES, dimensionEntryRules.getEffectiveRules(SALARIA));
    }
    private EntryRules createRules(int quota, String fee) {
        return new EntryRules(quota, new Piece(new BigDecimal(fee)));
    }

    // givenSubmittedRules_WhenGettingBeforeHearing…, givenMultipleSubmissions… et
    // givenEffectiveRules_WhenSubmittingNewRules…. Ils testent la logique du
    // domaine, qu’un mock ne peut pas simuler. Mettre ici.
    /*
     * @Test void
     * givenEffectiveRules_WhenSubmittingNewRules_ThenOldRulesAreReturned() {
     * resource.submitRules(SALARIA, createRequest(QUOTA, FEE));
     *
     * resource.submitRules(SALARIA, createRequest(6, "300.00"));
     *
     * Response response = resource.getEffectiveRules(SALARIA); EntryRulesResponse
     * result = (EntryRulesResponse) response.getEntity();
     *
     * assertAll( () -> assertEquals(4, result.getEntryQuota()), () -> assertEquals(
     * new BigDecimal(FEE), result.getCrossingFee()));
     *
     */
    /*
     * @Test void
     * givenSubmittedRules_WhenGettingBeforeHearing_ThenRespondsNotFound() {
     * resource.submitRules(SALARIA, createRequest(QUOTA, FEE));
     *
     * Response response = getEffectiveRulesThroughErrorMapping(SALARIA);
     *
     * assertEquals(404, response.getStatus());
     */
    /*
     * @Test void
     * givenMultipleSubmissions_WhenApplying_ThenLastSubmissionIsReturned() {
     * resource.submitRules(SALARIA, createRequest(QUOTA, FEE));
     * resource.submitRules(SALARIA, createRequest(6, "300.00"));
     *
     * Response response = resource.getEffectiveRules(SALARIA); EntryRulesResponse
     * result = (EntryRulesResponse) response.getEntity();
     *
     * assertAll( () -> assertEquals(6, result.getEntryQuota()), () -> assertEquals(
     * new BigDecimal("300.00"), result.getCrossingFee())); }
     */

}
