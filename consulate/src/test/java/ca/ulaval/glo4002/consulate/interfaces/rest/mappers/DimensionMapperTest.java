package ca.ulaval.glo4002.consulate.interfaces.rest.mappers;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.consulate.domain.dimensions.HomeDimension;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneStation;
import ca.ulaval.glo4002.consulate.interfaces.rest.dto.response.DimensionResponse;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DimensionMapperTest {

    private static final Map<HomeDimension, LaneStation> MAP_WITH_NO_DIMENSIONS = Map.of();
    private static final HomeDimension A_DIMENSION = HomeDimension.SALARIA;
    private static final HomeDimension ANOTHER_DIMENSION = HomeDimension.NIMBE;
    private static final LaneStation ANY_LANES_STATION = new LaneStation();
    private static final Map<HomeDimension, LaneStation> A_MAP_WITH_DIMENSIONS = Map.of(
            A_DIMENSION, ANY_LANES_STATION,
            ANOTHER_DIMENSION, ANY_LANES_STATION);

    @Mock
    private EntryRulesMapper entryRulesMapper;

    @InjectMocks
    private DimensionMapper dimensionMapper;

    @Test
    void givenDimensionsAreEmpty_whenToResponse_thenEmptyResponse() {
        List<DimensionResponse> result = dimensionMapper.toResponse(MAP_WITH_NO_DIMENSIONS);

        assertEquals(0, result.size());
    }

    @Test
    void whenToResponse_thenMapsAllDimensions() {
        List<DimensionResponse> dimensionResponse = dimensionMapper.toResponse(A_MAP_WITH_DIMENSIONS);

        assertEquals(2, dimensionResponse.size());
        assertTrue(dimensionResponse.stream().anyMatch(response -> response.dimension.equals(A_DIMENSION.name())));
        assertTrue(
                dimensionResponse.stream().anyMatch(response -> response.dimension.equals(ANOTHER_DIMENSION.name())));
        verify(entryRulesMapper, times(2)).toResponse(any());
    }
}
