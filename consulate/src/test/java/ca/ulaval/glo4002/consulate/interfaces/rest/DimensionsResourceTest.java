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
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneStation;
import ca.ulaval.glo4002.consulate.interfaces.rest.dto.response.DimensionResponse;
import ca.ulaval.glo4002.consulate.interfaces.rest.mappers.DimensionMapper;
import jakarta.ws.rs.core.Response;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DimensionsResourceTest {

    private static final HomeDimension ANY_DIMENSION = HomeDimension.SALARIA;
    private static final LaneStation SOME_LANE_STATION = new LaneStation();
    private static final Map<HomeDimension, LaneStation> SOME_EFFECTIVE_RULES = Map.of(ANY_DIMENSION,
            SOME_LANE_STATION);
    private static final List<DimensionResponse> A_RESPONSE = List
            .of(new DimensionResponse(ANY_DIMENSION.name(), List.of()));

    @Mock
    private ConsulateService service;

    @Mock
    private DimensionMapper mapper;

    @InjectMocks
    private DimensionsResource resource;

    @Test
    void whenGettingDimensionsLanes_thenReturnsOkStatus() {
        when(service.getEffectiveRules()).thenReturn(SOME_EFFECTIVE_RULES);
        when(mapper.toResponse(SOME_EFFECTIVE_RULES)).thenReturn(A_RESPONSE);

        Response response = resource.getDimensionsLanes();

        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
    }

    @Test
    void whenGettingDimensionsLanes_thenReturnsMappedEffectiveRules() {
        when(service.getEffectiveRules()).thenReturn(SOME_EFFECTIVE_RULES);
        when(mapper.toResponse(SOME_EFFECTIVE_RULES)).thenReturn(A_RESPONSE);

        Response response = resource.getDimensionsLanes();

        assertEquals(A_RESPONSE, response.getEntity());
    }
}
