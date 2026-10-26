package ca.ulaval.glo4002.consulate.interfaces.rest.mappers;

import java.math.BigDecimal;

import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.EntryRules;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.Lane;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneEntryType;
import ca.ulaval.glo4002.consulate.interfaces.rest.dto.request.LaneItemRequest;

public class LaneMapper {

    public Lane toDomain(LaneItemRequest laneItemRequest) {
        return new Lane(
                LaneEntryType.fromString(laneItemRequest.lane),
                new EntryRules(
                        laneItemRequest.entryQuota,
                        BigDecimal.valueOf(laneItemRequest.crossingFee)));
    }
}
