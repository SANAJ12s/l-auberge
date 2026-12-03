package ca.ulaval.glo4002.consulate.interfaces.rest.mappers;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.consulate.domain.Piece;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.Lane;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneEntryType;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneStation;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneStatus;
import ca.ulaval.glo4002.consulate.interfaces.rest.dto.request.EntryRulesRequest;
import ca.ulaval.glo4002.consulate.interfaces.rest.dto.request.LaneItemRequest;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;

class EntryRulesMapperTest {

    private static final EntryRulesRequest CONVOY_ONLY_REQUEST = new EntryRulesRequest(
            List.of(new LaneItemRequest("CONVOY", 5, new BigDecimal("80.00"))));

    private final EntryRulesMapper mapper = new EntryRulesMapper(new LaneMapper());

    @Test
    void whenMappingRequest_thenDomainHasCorrectLanes() {
        LaneStation laneStation = mapper.toDomain(CONVOY_ONLY_REQUEST);

        Lane convoy = laneStation.getLanes().getFirst();
        assertAll(
                () -> assertEquals(List.of(LaneEntryType.CONVOY),
                        laneStation.getLanes().stream().map(Lane::getLaneEntryType).toList()),
                () -> assertEquals(LaneStatus.SERVED, convoy.getLaneStatus()),
                () -> assertEquals(5, convoy.getEntryRules().entryQuota()),
                () -> assertEquals(new Piece(new BigDecimal("80.00")), convoy.getEntryRules().crossingFee()),
                () -> assertEquals(3, convoy.getDepartureThreshold()),
                () -> assertEquals(0, convoy.getWaitingTravellers()));
    }

    @Test
    void whenMappingRequestTwice_thenEachSubmissionHasItsOwnLanes() {
        assertNotSame(mapper.toDomain(CONVOY_ONLY_REQUEST), mapper.toDomain(CONVOY_ONLY_REQUEST));
    }
}
