package ca.ulaval.glo4002.consulate.interfaces.rest.dto.response;

import java.math.BigDecimal;

public class LaneResponse {

    public String lane;
    public String status;
    public Integer entryQuota;
    public BigDecimal crossingFee;
    public int waitingTravellers;
    public Integer departureThreshold;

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
