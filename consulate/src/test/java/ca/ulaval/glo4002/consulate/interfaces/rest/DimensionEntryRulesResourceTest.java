package ca.ulaval.glo4002.consulate.interfaces.rest;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.consulate.application.dimensions.DimensionEntryRulesService;
import ca.ulaval.glo4002.consulate.domain.Consulate;
import ca.ulaval.glo4002.consulate.domain.ConsulateRepository;
import ca.ulaval.glo4002.consulate.domain.dimensions.Dimension;
import ca.ulaval.glo4002.consulate.domain.dimensions.NoEntryRulesException;
import ca.ulaval.glo4002.consulate.infrastructure.ConsulateRepositoryInMemory;
import ca.ulaval.glo4002.consulate.interfaces.rest.dto.EntryRulesRequest;
import ca.ulaval.glo4002.consulate.interfaces.rest.dto.EntryRulesResponse;
import ca.ulaval.glo4002.consulate.interfaces.rest.dto.response.ExceptionResponse;
import ca.ulaval.glo4002.consulate.interfaces.rest.mappers.exceptions.NoEntryRulesExceptionMapper;
import jakarta.ws.rs.core.Response;

import static org.junit.jupiter.api.Assertions.*;

class DimensionEntryRulesResourceTest {

    private static final Dimension SALARIA = Dimension.SALARIA;

    private Consulate consulate;
    private DimensionEntryRulesResource resource;

    @BeforeEach
    void setUp() {
        ConsulateRepository repository = new ConsulateRepositoryInMemory();
        consulate = repository.getConsulate();
        DimensionEntryRulesService service = new DimensionEntryRulesService(repository);

        resource = new DimensionEntryRulesResource(service);
    }

    @Test
    void givenValidRulesWhenSubmittingThenReturnsAccepted() {
        EntryRulesRequest request = createRequest(4, "500.00");

        Response response = resource.submitRules(SALARIA, request);

        assertEquals(202, response.getStatus());
    }

    @Test
    void givenNoEffectiveRulesWhenGettingThenRespondsNotFoundWithNoEntryRulesError() {
        Response response = getEffectiveRulesThroughErrorMapping(SALARIA);
        ExceptionResponse error = (ExceptionResponse) response.getEntity();

        assertAll(
                () -> assertEquals(404, response.getStatus()),
                () -> assertEquals("NO_ENTRY_RULES", error.error),
                () -> assertEquals(
                        "dimension SALARIA has no entry rules in effect",
                        error.description));
    }

    @Test
    void givenSubmittedRulesWhenGettingBeforeHearingThenRespondsNotFound() {
        resource.submitRules(SALARIA, createRequest(4, "500.00"));

        Response response = getEffectiveRulesThroughErrorMapping(SALARIA);

        assertEquals(404, response.getStatus());
    }

    @Test
    void givenAppliedRulesWhenGettingThenReturnsOk() {
        resource.submitRules(SALARIA, createRequest(4, "500.00"));
        consulate.executeHearing();

        Response response = resource.getEffectiveRules(SALARIA);

        assertEquals(200, response.getStatus());
    }

    @Test
    void givenAppliedRulesWhenGettingThenReturnsCorrectValues() {
        resource.submitRules(SALARIA, createRequest(4, "500.00"));
        consulate.executeHearing();

        Response response = resource.getEffectiveRules(SALARIA);
        EntryRulesResponse result = (EntryRulesResponse) response.getEntity();

        assertAll(
                () -> assertEquals(SALARIA, result.getDimension()),
                () -> assertEquals(4, result.getEntryQuota()),
                () -> assertEquals(
                        new BigDecimal("500.00"),
                        result.getCrossingFee()));
    }

    @Test
    void givenMultipleSubmissionsWhenApplyingThenLastSubmissionIsReturned() {
        resource.submitRules(SALARIA, createRequest(4, "500.00"));
        resource.submitRules(SALARIA, createRequest(6, "300.00"));

        consulate.executeHearing();

        Response response = resource.getEffectiveRules(SALARIA);
        EntryRulesResponse result = (EntryRulesResponse) response.getEntity();

        assertAll(
                () -> assertEquals(6, result.getEntryQuota()),
                () -> assertEquals(
                        new BigDecimal("300.00"),
                        result.getCrossingFee()));
    }

    @Test
    void givenEffectiveRulesWhenSubmittingNewRulesThenOldRulesAreReturned() {
        resource.submitRules(SALARIA, createRequest(4, "500.00"));
        consulate.executeHearing();

        resource.submitRules(SALARIA, createRequest(6, "300.00"));

        Response response = resource.getEffectiveRules(SALARIA);
        EntryRulesResponse result = (EntryRulesResponse) response.getEntity();

        assertAll(
                () -> assertEquals(4, result.getEntryQuota()),
                () -> assertEquals(
                        new BigDecimal("500.00"),
                        result.getCrossingFee()));
    }

    private Response getEffectiveRulesThroughErrorMapping(Dimension dimension) {
        NoEntryRulesException exception = assertThrows(
                NoEntryRulesException.class,
                () -> resource.getEffectiveRules(dimension));

        return new NoEntryRulesExceptionMapper().toResponse(exception);
    }

    private EntryRulesRequest createRequest(int quota, String fee) {
        EntryRulesRequest request = new EntryRulesRequest();
        request.setEntryQuota(quota);
        request.setCrossingFee(new BigDecimal(fee));
        return request;
    }
}
