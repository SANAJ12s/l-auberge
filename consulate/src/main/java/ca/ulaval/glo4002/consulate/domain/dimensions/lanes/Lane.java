package ca.ulaval.glo4002.consulate.domain.dimensions.lanes;

import java.math.BigDecimal;

public class Lane {

    private LaneEntryType laneEntryType;
    private LaneStatus laneStatus;
    private EntryRules entryRules;
    private int waitingTravellers;
    private Integer departureThreshold;

    public Lane(LaneEntryType laneEntryType, EntryRules entryRules) {
        this.laneEntryType = laneEntryType;
        this.entryRules = entryRules;
        this.laneStatus = LaneStatus.SERVED;
        this.waitingTravellers = 0;
        this.departureThreshold = calculateDepartureThreshold();
    }

    public Lane(LaneEntryType laneEntryType, LaneStatus laneStatus, EntryRules entryRules, int waitingTravellers,
            Integer departureThreshold) {
        this.laneEntryType = laneEntryType;
        this.laneStatus = laneStatus;
        this.entryRules = entryRules;
        this.waitingTravellers = waitingTravellers;
        this.departureThreshold = departureThreshold;
    }

    private Integer calculateDepartureThreshold() {
        if (laneEntryType.equals(LaneEntryType.CONVOY)) {
            return entryRules.calculateThreshold();
        } else {
            return null;
        }
    }

    public void updateRules(Integer entryQuota, BigDecimal crossingFee) {
        setLaneStatus(LaneStatus.SERVED);
        setEntryRules(new EntryRules(entryQuota, crossingFee));
        setDepartureThreshold(calculateDepartureThreshold());
    }

    public Lane copy() {
        return new Lane(laneEntryType, laneStatus, entryRules.copy(), waitingTravellers, departureThreshold);
    }

    public void addWaitingTraveller() {
        this.waitingTravellers++;
    }

    public LaneEntryType getLaneEntryType() {
        return laneEntryType;
    }

    public void setLaneEntryType(LaneEntryType laneEntryType) {
        this.laneEntryType = laneEntryType;
    }

    public LaneStatus getLaneStatus() {
        return laneStatus;
    }

    public void setLaneStatus(LaneStatus laneStatus) {
        this.laneStatus = laneStatus;
    }

    public EntryRules getEntryRules() {
        return entryRules;
    }

    public void setEntryRules(EntryRules entryRules) {
        this.entryRules = entryRules;
    }

    public int getWaitingTravellers() {
        return waitingTravellers;
    }

    public void setWaitingTravellers(int waitingTravellers) {
        this.waitingTravellers = waitingTravellers;
    }

    public Integer getDepartureThreshold() {
        return departureThreshold;
    }

    public void setDepartureThreshold(Integer departureThreshold) {
        this.departureThreshold = departureThreshold;
    }

    public void closeLane() {
        setLaneStatus(LaneStatus.CLOSED);
        entryRules.setEntryQuota(null);
        entryRules.setCrossingFee(null);
        setDepartureThreshold(null);
    }

    public boolean isOpen() {
        return laneStatus == LaneStatus.SERVED;
    }
}
