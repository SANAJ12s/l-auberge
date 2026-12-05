package ca.ulaval.glo4002.consulate.interfaces.rest.mappers;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.consulate.domain.Piece;
import ca.ulaval.glo4002.consulate.domain.dimensions.HomeDimension;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.FeeUnit;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneEntryType;
import ca.ulaval.glo4002.consulate.domain.hearing.CrossingReport;
import ca.ulaval.glo4002.consulate.domain.hearing.HearingReport;
import ca.ulaval.glo4002.consulate.interfaces.rest.dto.response.hearing.CrossingResponse;
import ca.ulaval.glo4002.consulate.interfaces.rest.dto.response.hearing.LastHearingResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class HearingReportMapperTest {

    private static final int A_HEARING_NUMBER = 5;
    private static final List<Integer> NIGHTS_READ = List.of(4, 5, 6, 7);
    private static final HomeDimension A_DIMENSION = HomeDimension.SALARIA;
    private static final int AN_ENTRY_QUOTA = 4;
    private static final int NO_QUOTA_USED = 0;
    private static final int ALL_QUOTA_LOST = AN_ENTRY_QUOTA;
    private static final List<String> NO_BOARDED_TRAVELLERS = List.of();
    private static final BigDecimal A_CROSSING_FEE = new BigDecimal("500.00");
    private static final BigDecimal NOTHING_COLLECTED = new BigDecimal("0.00");
    private static final LaneEntryType A_LANE = LaneEntryType.PORTAL;
    private static final FeeUnit A_FEE_UNIT = FeeUnit.PER_TRAVELLER;
    private static final int CURRENT_ENTRY_QUOTA = 200;
    private static final int CURRENT_QUOTA_USED = 180;
    private static final int CURRENT_QUOTA_LOST = 20;
    private static final List<String> CURRENT_BOARDED_TRAVELLERS = List.of("EX-01", "EX-03");
    private static final BigDecimal CURRENT_CROSSING_FEE = new BigDecimal("1000.00");
    private static final BigDecimal CURRENT_FEE_PER_UNIT = new BigDecimal("5.56");
    private static final BigDecimal CURRENT_COLLECTED = new BigDecimal("1000.80");

    private final HearingReportMapper mapper = new HearingReportMapper();

    @Test
    void whenMappingHearingReport_thenMapsAllFields() {
        CrossingReport crossing = new CrossingReport(
                A_DIMENSION,
                A_LANE,
                AN_ENTRY_QUOTA,
                NO_QUOTA_USED,
                ALL_QUOTA_LOST,
                NO_BOARDED_TRAVELLERS,
                new Piece(A_CROSSING_FEE),
                A_FEE_UNIT,
                null,
                null);
        HearingReport report = new HearingReport(A_HEARING_NUMBER, NIGHTS_READ, List.of(crossing));

        LastHearingResponse response = mapper.toResponse(report);
        CrossingResponse crossingResponse = response.crossings().getFirst();

        assertEquals(A_HEARING_NUMBER, response.number());
        assertEquals(NIGHTS_READ, response.nightsRead());
        assertEquals(NOTHING_COLLECTED, response.totalCollected());
        assertEquals(A_DIMENSION.name(), crossingResponse.dimension());
        assertEquals(A_LANE.name(), crossingResponse.lane());
        assertEquals(A_FEE_UNIT.name(), crossingResponse.feeUnit());
        assertEquals(AN_ENTRY_QUOTA, crossingResponse.entryQuota());
        assertEquals(NO_QUOTA_USED, crossingResponse.quotaUsed());
        assertEquals(ALL_QUOTA_LOST, crossingResponse.quotaLost());
        assertEquals(NO_BOARDED_TRAVELLERS, crossingResponse.boardedTravellers());
        assertEquals(A_CROSSING_FEE, crossingResponse.crossingFee());
        assertNull(crossingResponse.feePerUnit());
        assertNull(crossingResponse.collected());
    }

    @Test
    void givenPaidAndUnpaidCrossings_whenMappingHearingReport_thenMapsFeesAndTotalCollected() {
        CrossingReport paidCrossing = new CrossingReport(
                A_DIMENSION,
                LaneEntryType.CURRENT,
                CURRENT_ENTRY_QUOTA,
                CURRENT_QUOTA_USED,
                CURRENT_QUOTA_LOST,
                CURRENT_BOARDED_TRAVELLERS,
                new Piece(CURRENT_CROSSING_FEE),
                FeeUnit.PER_KG,
                new Piece(CURRENT_FEE_PER_UNIT),
                new Piece(CURRENT_COLLECTED));
        CrossingReport unpaidCrossing = new CrossingReport(
                A_DIMENSION,
                A_LANE,
                AN_ENTRY_QUOTA,
                NO_QUOTA_USED,
                ALL_QUOTA_LOST,
                NO_BOARDED_TRAVELLERS,
                new Piece(A_CROSSING_FEE),
                A_FEE_UNIT,
                null,
                null);
        HearingReport report = new HearingReport(A_HEARING_NUMBER, NIGHTS_READ, List.of(paidCrossing, unpaidCrossing));

        LastHearingResponse response = mapper.toResponse(report);
        CrossingResponse crossingResponse = response.crossings().getFirst();

        assertEquals(CURRENT_COLLECTED, response.totalCollected());
        assertEquals(LaneEntryType.CURRENT.name(), crossingResponse.lane());
        assertEquals(FeeUnit.PER_KG.name(), crossingResponse.feeUnit());
        assertEquals(CURRENT_QUOTA_USED, crossingResponse.quotaUsed());
        assertEquals(CURRENT_QUOTA_LOST, crossingResponse.quotaLost());
        assertEquals(CURRENT_BOARDED_TRAVELLERS, crossingResponse.boardedTravellers());
        assertEquals(CURRENT_CROSSING_FEE, crossingResponse.crossingFee());
        assertEquals(CURRENT_FEE_PER_UNIT, crossingResponse.feePerUnit());
        assertEquals(CURRENT_COLLECTED, crossingResponse.collected());
    }
}
