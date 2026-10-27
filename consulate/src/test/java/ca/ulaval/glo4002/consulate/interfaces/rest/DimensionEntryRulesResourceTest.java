package ca.ulaval.glo4002.consulate.interfaces.rest;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.consulate.application.ConsulateService;
import ca.ulaval.glo4002.consulate.domain.dimensions.Dimension;
import ca.ulaval.glo4002.consulate.domain.dimensions.EntryRules;
import ca.ulaval.glo4002.consulate.domain.dimensions.NoEntryRulesException;
import ca.ulaval.glo4002.consulate.interfaces.rest.dto.request.EntryRulesRequest;
import ca.ulaval.glo4002.consulate.interfaces.rest.dto.response.ExceptionResponse;
import ca.ulaval.glo4002.consulate.interfaces.rest.mappers.EntryRulesMapper;
import ca.ulaval.glo4002.consulate.interfaces.rest.mappers.exceptions.NoEntryRulesExceptionMapper;
import jakarta.ws.rs.core.Response;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DimensionEntryRulesResourceTest {

    private static final Dimension SALARIA = Dimension.SALARIA;
    private static final int QUOTA = 4;
    private static final float FEE = 500.00F;
    private static final EntryRules ENTRY_RULES = new EntryRules(QUOTA, BigDecimal.valueOf(FEE));

    @Mock
    private ConsulateService service;
    @Mock
    private EntryRulesMapper mapper;

    @InjectMocks
    private DimensionEntryRulesResource resource;

    @Test
    void givenValidRules_WhenSubmitting_ThenReturnsAccepted() {
        Response response = resource.submitRules(SALARIA, createRequest(QUOTA, FEE));

        assertEquals(202, response.getStatus());
    }

    @Test
    void givenValidRules_WhenSubmitting_ThenDelegatesToConsulateService() {
        EntryRulesRequest request = createRequest(QUOTA, FEE);
        when(mapper.toDomain(request)).thenReturn(ENTRY_RULES);

        resource.submitRules(SALARIA, request);

        verify(service).submitRules(SALARIA, ENTRY_RULES);
    }

    @Test
    void givenNoEffectiveRules_WhenGetting_ThenRespondsNotFoundWithNoEntryRulesError() {
        when(service.getEffectiveRules(SALARIA)).thenThrow(new NoEntryRulesException(SALARIA));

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
    void givenAppliedRules_WhenGetting_ThenReturnsOk() {
        when(service.getEffectiveRules(SALARIA)).thenReturn(ENTRY_RULES);

        Response response = resource.getEffectiveRules(SALARIA);

        assertEquals(200, response.getStatus());
    }



    private Response getEffectiveRulesThroughErrorMapping(Dimension dimension) {
        NoEntryRulesException exception = assertThrows(
                NoEntryRulesException.class,
                () -> resource.getEffectiveRules(dimension));

        return new NoEntryRulesExceptionMapper().toResponse(exception);
    }

    private EntryRulesRequest createRequest(int quota, float fee) {
        EntryRulesRequest request = new EntryRulesRequest();
        request.setEntryQuota(quota);
        request.setCrossingFee(fee);
        return request;
    }
}
