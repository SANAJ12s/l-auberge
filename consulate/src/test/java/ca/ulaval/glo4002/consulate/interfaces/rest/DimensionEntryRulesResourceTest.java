package ca.ulaval.glo4002.consulate.interfaces.rest;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.consulate.application.ConsulateService;
import ca.ulaval.glo4002.consulate.domain.dimensions.HomeDimension;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.Lanes;
import ca.ulaval.glo4002.consulate.interfaces.rest.dto.request.EntryRulesRequest;
import ca.ulaval.glo4002.consulate.interfaces.rest.mappers.EntryRulesMapper;
import jakarta.ws.rs.core.Response;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DimensionEntryRulesResourceTest {

    private static final HomeDimension ANY_DIMENSION = HomeDimension.SALARIA;
    private static final EntryRulesRequest AN_ENTRY_RULES_REQUEST = new EntryRulesRequest(List.of());

    private static final Lanes CORRESPONDING_LANES = new Lanes();
    private static final Map<HomeDimension, Lanes> EFFECTIVE_RULES = Map.of(ANY_DIMENSION, CORRESPONDING_LANES);

    @Mock
    private ConsulateService service;

    @Mock
    private EntryRulesMapper mapper;

    @InjectMocks
    private DimensionEntryRulesResource resource;

    @Test
    void whenSubmitRules_thenDelegatesToMapper() {
        when(service.getEffectiveRules()).thenReturn(EFFECTIVE_RULES);
        when(mapper.toDomain(AN_ENTRY_RULES_REQUEST, CORRESPONDING_LANES))
                .thenReturn(CORRESPONDING_LANES);

        resource.submitRules(ANY_DIMENSION, AN_ENTRY_RULES_REQUEST);

        verify(mapper).toDomain(AN_ENTRY_RULES_REQUEST, CORRESPONDING_LANES);
    }

    @Test
    void whenSubmitRules_thenDelegatesToService() {
        when(service.getEffectiveRules()).thenReturn(EFFECTIVE_RULES);
        when(mapper.toDomain(AN_ENTRY_RULES_REQUEST, CORRESPONDING_LANES))
                .thenReturn(CORRESPONDING_LANES);

        resource.submitRules(ANY_DIMENSION, AN_ENTRY_RULES_REQUEST);

        verify(service).submitRules(ANY_DIMENSION, CORRESPONDING_LANES);
    }

    @Test
    void whenSubmitRules_thenReturnsAcceptedStatus() {
        when(service.getEffectiveRules()).thenReturn(EFFECTIVE_RULES);
        when(mapper.toDomain(AN_ENTRY_RULES_REQUEST, CORRESPONDING_LANES))
                .thenReturn(CORRESPONDING_LANES);

        Response response = resource.submitRules(ANY_DIMENSION, AN_ENTRY_RULES_REQUEST);

        assertEquals(Response.Status.ACCEPTED.getStatusCode(), response.getStatus());
    }
}
