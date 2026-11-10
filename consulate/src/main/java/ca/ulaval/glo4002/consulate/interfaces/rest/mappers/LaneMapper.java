package ca.ulaval.glo4002.consulate.interfaces.rest.mappers;

import ca.ulaval.glo4002.consulate.domain.Piece;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.EntryRules;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.Lane;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneEntryType;
import ca.ulaval.glo4002.consulate.interfaces.rest.dto.request.LaneItemRequest;
import ca.ulaval.glo4002.consulate.interfaces.rest.dto.response.LaneResponse;

public class LaneMapper {

    public Lane toDomain(LaneItemRequest laneItemRequest) {
        return new Lane(
                LaneEntryType.fromString(laneItemRequest.lane()),
                new EntryRules(
                        laneItemRequest.entryQuota(),
                        new Piece(laneItemRequest.crossingFee())));
    }

    public LaneResponse toResponse(Lane lane) {
        return new LaneResponse(
                lane.getLaneEntryType().toString(),
                lane.getLaneStatus().toString(),
                lane.getEntryRules().getEntryQuota(),
                PieceMapper.toAmount(lane.getEntryRules().getCrossingFee()),
                lane.getWaitingTravellers(),
                lane.getDepartureThreshold());
    }
}
