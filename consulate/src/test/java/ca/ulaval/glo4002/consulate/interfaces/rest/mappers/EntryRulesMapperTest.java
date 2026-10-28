package ca.ulaval.glo4002.consulate.interfaces.rest.mappers;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.Lane;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneEntryType;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneStatus;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.Lanes;
import ca.ulaval.glo4002.consulate.interfaces.rest.dto.request.EntryRulesRequest;
import ca.ulaval.glo4002.consulate.interfaces.rest.dto.request.LaneItemRequest;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;

class EntryRulesMapperTest {

    private static final EntryRulesRequest CONVOY_ONLY_REQUEST = new EntryRulesRequest(
            List.of(new LaneItemRequest("CONVOY", 5, new BigDecimal("80.00"))));

    private final EntryRulesMapper mapper = new EntryRulesMapper(new LaneMapper());

    @Test
    void whenMappingRequest_thenBuildsNewLanesFromRequestOnly() {
        Lanes lanes = mapper.toDomain(CONVOY_ONLY_REQUEST);

        Lane convoy = lanes.get(LaneEntryType.CONVOY);
        Lane portal = lanes.get(LaneEntryType.PORTAL);
        assertAll(
                () -> assertEquals(LaneStatus.SERVED, convoy.getLaneStatus()),
                () -> assertEquals(5, convoy.getEntryRules().getEntryQuota()),
                () -> assertEquals(new BigDecimal("80.00"), convoy.getEntryRules().getCrossingFee()),
                () -> assertEquals(3, convoy.getDepartureThreshold()),
                () -> assertEquals(0, convoy.getWaitingTravellers()),
                () -> assertEquals(LaneStatus.CLOSED, portal.getLaneStatus()),
                () -> assertNull(portal.getEntryRules().getCrossingFee()),
                () -> assertEquals(LaneStatus.CLOSED, lanes.get(LaneEntryType.CURRENT).getLaneStatus()),
                () -> assertEquals(0, portal.getWaitingTravellers()));
    }

    @Test
    void whenMappingRequestTwice_thenEachSubmissionHasItsOwnLanes() {
        assertNotSame(mapper.toDomain(CONVOY_ONLY_REQUEST), mapper.toDomain(CONVOY_ONLY_REQUEST));
    }
}
