package ca.ulaval.glo4002.consulate.interfaces.rest;

import ca.ulaval.glo4002.consulate.application.dimensions.DimensionEntryRulesService;
import ca.ulaval.glo4002.consulate.domain.dimensions.Dimension;
import ca.ulaval.glo4002.consulate.domain.dimensions.DimensionEntryRules;
import ca.ulaval.glo4002.consulate.interfaces.rest.dto.EntryRulesRequest;
import ca.ulaval.glo4002.consulate.interfaces.rest.dto.EntryRulesResponse;

import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class DimensionEntryRulesResourceTest {

    private static final Dimension SALARIA = Dimension.SALARIA;

    private DimensionEntryRules dimensionEntryRules;
    private DimensionEntryRulesResource resource;

    @BeforeEach
    void setUp() {
        dimensionEntryRules = new DimensionEntryRules();

        DimensionEntryRulesService service =
                new DimensionEntryRulesService(dimensionEntryRules);

        resource = new DimensionEntryRulesResource(service);
    }

    @Test
    void givenValidRulesWhenSubmittingThenReturnsAccepted() {
        EntryRulesRequest request = createRequest(4, "500.00");

        Response response = resource.submitRules(SALARIA, request);

        assertEquals(202, response.getStatus());
    }

    @Test
    void givenNoEffectiveRulesWhenGettingThenReturnsNotFound() {
        Response response = resource.getEffectiveRules(SALARIA);

        assertEquals(404, response.getStatus());
    }

    @Test
    void givenNoEffectiveRulesWhenGettingThenReturnsExpectedError() {
        Response response = resource.getEffectiveRules(SALARIA);

        Map<?, ?> error = (Map<?, ?>) response.getEntity();

        assertEquals("NO_ENTRY_RULES", error.get("error"));
        assertEquals(
                "dimension SALARIA has no entry rules in effect",
                error.get("description")
        );
    }

    @Test
    void givenSubmittedRulesWhenGettingBeforeHearingThenReturnsNotFound() {
        resource.submitRules(SALARIA, createRequest(4, "500.00"));

        Response response = resource.getEffectiveRules(SALARIA);

        assertEquals(404, response.getStatus());
    }

    @Test
    void givenAppliedRulesWhenGettingThenReturnsOk() {
        resource.submitRules(SALARIA, createRequest(4, "500.00"));
        dimensionEntryRules.applyPendingRules();

        Response response = resource.getEffectiveRules(SALARIA);

        assertEquals(200, response.getStatus());
    }

    @Test
    void givenAppliedRulesWhenGettingThenReturnsCorrectValues() {
        resource.submitRules(SALARIA, createRequest(4, "500.00"));
        dimensionEntryRules.applyPendingRules();

        Response response = resource.getEffectiveRules(SALARIA);
        EntryRulesResponse result =
                (EntryRulesResponse) response.getEntity();

        assertAll(
                () -> assertEquals(SALARIA, result.getDimension()),
                () -> assertEquals(4, result.getEntryQuota()),
                () -> assertEquals(
                        new BigDecimal("500.00"),
                        result.getCrossingFee()
                )
        );
    }

    @Test
    void givenMultipleSubmissionsWhenApplyingThenLastSubmissionIsReturned() {
        resource.submitRules(SALARIA, createRequest(4, "500.00"));
        resource.submitRules(SALARIA, createRequest(6, "300.00"));

        dimensionEntryRules.applyPendingRules();

        Response response = resource.getEffectiveRules(SALARIA);
        EntryRulesResponse result =
                (EntryRulesResponse) response.getEntity();

        assertAll(
                () -> assertEquals(6, result.getEntryQuota()),
                () -> assertEquals(
                        new BigDecimal("300.00"),
                        result.getCrossingFee()
                )
        );
    }

    @Test
    void givenEffectiveRulesWhenSubmittingNewRulesThenOldRulesAreReturned() {
        resource.submitRules(SALARIA, createRequest(4, "500.00"));
        dimensionEntryRules.applyPendingRules();

        resource.submitRules(SALARIA, createRequest(6, "300.00"));

        Response response = resource.getEffectiveRules(SALARIA);
        EntryRulesResponse result =
                (EntryRulesResponse) response.getEntity();

        assertAll(
                () -> assertEquals(4, result.getEntryQuota()),
                () -> assertEquals(
                        new BigDecimal("500.00"),
                        result.getCrossingFee()
                )
        );
    }

    private EntryRulesRequest createRequest(int quota, String fee) {
        EntryRulesRequest request = new EntryRulesRequest();
        request.setEntryQuota(quota);
        request.setCrossingFee(new BigDecimal(fee));
        return request;
    }
}