package ca.ulaval.glo4002.consulate.interfaces.rest.dto.response.hearing;

import java.math.BigDecimal;
import java.util.List;

public record LastHearingResponse(
        int number, List<Integer> nightsRead, List<CrossingResponse> crossings, BigDecimal totalCollected) {

    public LastHearingResponse {
        nightsRead = List.copyOf(nightsRead);
        crossings = List.copyOf(crossings);
    }
}
