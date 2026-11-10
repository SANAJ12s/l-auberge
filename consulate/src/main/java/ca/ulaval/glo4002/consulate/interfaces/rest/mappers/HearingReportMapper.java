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
                report.crossings()
                        .stream()
                        .map(this::toResponse)
                        .toList(),
                report.totalCollected().getAmount());
    }

    private CrossingResponse toResponse(CrossingReport crossing) {
        return new CrossingResponse(
                crossing.dimension().name(),
                crossing.lane().name(),
                crossing.entryQuota(),
                crossing.quotaUsed(),
                crossing.quotaLost(),
                crossing.boardedTravellers(),
                PieceMapper.toAmount(crossing.crossingFee()),
                crossing.feeUnit().name(),
                PieceMapper.toAmount(crossing.feePerUnit()),
                PieceMapper.toAmount(crossing.collected()));
    }
}
