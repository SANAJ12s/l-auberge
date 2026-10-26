package ca.ulaval.glo4002.consulate.domain.dimensions.lanes;

public class Lane {

    private LaneEntryType laneEntryType;
    private LaneStatus laneStatus;
    private EntryRules entryRules;

    public Lane(LaneEntryType laneEntryType, EntryRules entryRules) {
        this.laneEntryType = laneEntryType;
        this.entryRules = entryRules;
        this.laneStatus = LaneStatus.SERVED;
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

    public void closeLane() {
        setLaneStatus(LaneStatus.CLOSED);
    }
}
