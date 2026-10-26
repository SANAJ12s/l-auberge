package ca.ulaval.glo4002.consulate.interfaces.rest.mappers;

import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.Lane;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.Lanes;
import ca.ulaval.glo4002.consulate.interfaces.rest.dto.request.EntryRulesRequest;

import java.util.ArrayList;

public class EntryRulesMapper {

    private LaneMapper laneMapper;

    public EntryRulesMapper(LaneMapper laneMapper) {
        this.laneMapper = laneMapper;
    }

    public Lanes toDomain(EntryRulesRequest request) {
        ArrayList<Lane> lanesList = new ArrayList<Lane>();
        request.lanes.stream()
                .map(laneMapper::toDomain)
                .forEach(lanesList::add);

        Lanes lanes = new Lanes();
        lanes.putLanes(lanesList);
        return lanes;
    }
}
