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

    private Integer calculateDepartureThreshold() {
        if (laneEntryType.equals(LaneEntryType.CONVOY) && laneStatus == LaneStatus.SERVED) {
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
        setDepartureThreshold(calculateDepartureThreshold());
    }

    public boolean isOpen() {
        return laneStatus == LaneStatus.SERVED;
    }
}
