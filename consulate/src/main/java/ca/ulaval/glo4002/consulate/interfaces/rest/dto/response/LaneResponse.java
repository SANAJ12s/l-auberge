package ca.ulaval.glo4002.consulate.interfaces.rest.dto.response;

import java.math.BigDecimal;

public class LaneResponse {

    public final String lane;
    public final String status;
    public final Integer entryQuota;
    public final BigDecimal crossingFee;
    public final int waitingTravellers;
    public final Integer departureThreshold;

    public LaneResponse(
            String lane,
            String status,
            Integer entryQuota,
            BigDecimal crossingFee,
            int waitingTravellers,
            Integer departureThreshold) {
        this.lane = lane;
        this.status = status;
        this.entryQuota = entryQuota;
        this.crossingFee = crossingFee;
        this.waitingTravellers = waitingTravellers;
        this.departureThreshold = departureThreshold;
    }
}
