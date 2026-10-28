package ca.ulaval.glo4002.consulate.interfaces.rest.mappers;

import java.util.List;

import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.Lane;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.Lanes;
import ca.ulaval.glo4002.consulate.interfaces.rest.dto.request.EntryRulesRequest;
import ca.ulaval.glo4002.consulate.interfaces.rest.dto.response.LaneResponse;
import jakarta.inject.Inject;

public class EntryRulesMapper {

    private LaneMapper laneMapper;

    @Inject
    public EntryRulesMapper(LaneMapper laneMapper) {
        this.laneMapper = laneMapper;
    }

    public Lanes toDomain(EntryRulesRequest request) {
        List<Lane> lanesList = request.lanes.stream()
                .map(laneMapper::toDomain)
                .toList();

        Lanes submittedLanes = new Lanes();
        submittedLanes.updateLaneRules(lanesList);

        return submittedLanes;
    }

    public List<LaneResponse> toResponse(Lanes lanes) {
        return lanes.values()
                .stream()
                .map(laneMapper::toResponse)
                .toList();
    }
}
