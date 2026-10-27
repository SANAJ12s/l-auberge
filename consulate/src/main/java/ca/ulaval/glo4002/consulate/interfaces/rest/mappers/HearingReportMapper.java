package ca.ulaval.glo4002.consulate.interfaces.rest.mappers;

import ca.ulaval.glo4002.consulate.domain.hearing.CrossingReport;
import ca.ulaval.glo4002.consulate.domain.hearing.HearingReport;
import ca.ulaval.glo4002.consulate.interfaces.rest.dto.response.hearing.CrossingResponse;
import ca.ulaval.glo4002.consulate.interfaces.rest.dto.response.hearing.LastHearingResponse;

public class HearingReportMapper {

    public LastHearingResponse toResponse(HearingReport report) {
        return new LastHearingResponse(
                report.number(),
                report.nightsRead(),
                report.crossings().stream().map(this::toResponse).toList(),
                report.totalCollected());
    }

    private CrossingResponse toResponse(CrossingReport crossing) {
        return new CrossingResponse(
                crossing.dimension().name(),
                crossing.entryQuota(),
                crossing.quotaUsed(),
                crossing.quotaLost(),
                crossing.boardedTravellers(),
                crossing.crossingFee(),
                crossing.feePerTraveller(),
                crossing.collected());
    }
}
