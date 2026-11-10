package ca.ulaval.glo4002.consulate.interfaces.rest.mappers;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.consulate.domain.Piece;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.EntryRules;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.Lane;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneEntryType;
import ca.ulaval.glo4002.consulate.interfaces.rest.dto.request.LaneItemRequest;
import ca.ulaval.glo4002.consulate.interfaces.rest.dto.response.LaneResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class LaneMapperTest {

    private static final int AN_ENTRY_QUOTA = 4;
    private static final BigDecimal A_PRECISE_CROSSING_FEE = new BigDecimal("1208986.11");
    private static final BigDecimal A_FEE_WITH_THREE_DECIMALS = new BigDecimal("12.345");
    private static final BigDecimal THE_FEE_ROUNDED_TO_EVEN_CENT = new BigDecimal("12.34");

    private final LaneMapper mapper = new LaneMapper();

    @Test
    void givenOpenLane_whenMappingToResponse_thenCrossingFeeKeepsItsPrecision() {
        Lane lane = new Lane(LaneEntryType.PORTAL, new EntryRules(AN_ENTRY_QUOTA, new Piece(A_PRECISE_CROSSING_FEE)));

        LaneResponse response = mapper.toResponse(lane);

        assertEquals(A_PRECISE_CROSSING_FEE, response.crossingFee);
    }

    @Test
    void givenClosedLane_whenMappingToResponse_thenCrossingFeeIsNull() {
        Lane lane = new Lane(LaneEntryType.PORTAL, new EntryRules(AN_ENTRY_QUOTA, new Piece(A_PRECISE_CROSSING_FEE)));
        lane.closeLane();

        LaneResponse response = mapper.toResponse(lane);

        assertNull(response.crossingFee);
    }

    @Test
    void givenFeeWithMoreThanTwoDecimals_whenMappingToDomain_thenFeeIsRoundedToEvenCent() {
        LaneItemRequest request = new LaneItemRequest(LaneEntryType.PORTAL.name(), AN_ENTRY_QUOTA,
                A_FEE_WITH_THREE_DECIMALS);

        Lane lane = mapper.toDomain(request);

        assertEquals(new Piece(THE_FEE_ROUNDED_TO_EVEN_CENT), lane.getEntryRules().getCrossingFee());
    }
}
