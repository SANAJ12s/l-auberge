package ca.ulaval.glo4002.consulate.interfaces.rest.mappers;

import java.util.List;

import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.Lane;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneStation;
import ca.ulaval.glo4002.consulate.interfaces.rest.dto.request.EntryRulesRequest;
import ca.ulaval.glo4002.consulate.interfaces.rest.dto.response.LaneResponse;
import jakarta.inject.Inject;

public class EntryRulesMapper {

    private final LaneMapper laneMapper;

    @Inject
    public EntryRulesMapper(LaneMapper laneMapper) {
        this.laneMapper = laneMapper;
    }

    public LaneStation toDomain(EntryRulesRequest request) {
        List<Lane> lanes = request.lanes()
                .stream()
                .map(laneMapper::toDomain)
                .toList();

        return new LaneStation(lanes);
    }

    public List<LaneResponse> toResponse(LaneStation laneStation) {
        return laneStation.getLanes()
                .stream()
                .map(laneMapper::toResponse)
                .toList();
    }
}
