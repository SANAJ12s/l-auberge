package ca.ulaval.glo4002.consulate.interfaces.rest.mappers;

import java.util.List;
import java.util.Map;

import ca.ulaval.glo4002.consulate.domain.dimensions.HomeDimension;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.Lanes;
import ca.ulaval.glo4002.consulate.interfaces.rest.dto.response.DimensionResponse;
import ca.ulaval.glo4002.consulate.interfaces.rest.mappers.EntryRulesMapper;
import jakarta.inject.Inject;

public class DimensionMapper {

    private final EntryRulesMapper entryRulesMapper;

    @Inject
    public DimensionMapper(EntryRulesMapper entryRulesMapper) {
        this.entryRulesMapper = entryRulesMapper;
    }

    public List<DimensionResponse> toResponse(Map<HomeDimension, Lanes> dimensions) {
        return dimensions.entrySet()
                .stream()
                .map(entry -> new DimensionResponse(
                        entry.getKey().name(),
                        entryRulesMapper.toResponse(entry.getValue())
                ))
                .toList();
    }
}