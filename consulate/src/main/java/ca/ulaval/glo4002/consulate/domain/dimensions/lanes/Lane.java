package ca.ulaval.glo4002.consulate.domain.dimensions.lanes;

import ca.ulaval.glo4002.consulate.domain.dimensions.HomeDimension;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.departure.DepartureRule;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.departure.DepartureRuleFactory;
import ca.ulaval.glo4002.consulate.domain.files.PassageFileArchive;

public class Lane {

    private final LaneEntryType laneEntryType;
    private final DepartureRule departureRule;
    private LaneStatus laneStatus;
    private EntryRules entryRules;
    private int waitingTravellers;

    public Lane(LaneEntryType laneEntryType, EntryRules entryRules) {
        this(laneEntryType, LaneStatus.SERVED, entryRules, 0);
    }

    public Lane(LaneEntryType laneEntryType, LaneStatus laneStatus, EntryRules entryRules, int waitingTravellers) {
        this.laneEntryType = laneEntryType;
        this.departureRule = new DepartureRuleFactory().createDepartureRule(laneEntryType);
        this.laneStatus = laneStatus;
        this.entryRules = entryRules;
        this.waitingTravellers = waitingTravellers;
    }

    public void updateRules(EntryRules entryRules) {
        this.laneStatus = LaneStatus.SERVED;
        this.entryRules = entryRules;
    }

    public void closeLane() {
        this.laneStatus = LaneStatus.CLOSED;
        this.entryRules = EntryRules.closed();
    }

    public void updateWaitingTravellers(HomeDimension dimension, PassageFileArchive passageFileArchive) {
        this.waitingTravellers = passageFileArchive.getPassageFilesReadyToBoard(dimension, laneEntryType).size();
    }

    public Lane copy() {
        return new Lane(laneEntryType, laneStatus, entryRules, waitingTravellers);
    }

    public LaneEntryType getLaneEntryType() {
        return laneEntryType;
    }

    public LaneStatus getLaneStatus() {
        return laneStatus;
    }

    public EntryRules getEntryRules() {
        return entryRules;
    }

    public int getWaitingTravellers() {
        return waitingTravellers;
    }

    public Integer getDepartureThreshold() {
        if (!isOpen()) {
            return null;
        }
        return departureRule.calculateThreshold(entryRules);
    }

    public boolean isOpen() {
        return laneStatus == LaneStatus.SERVED;
    }

    public boolean allowsDeparture(int quotaUsed) {
        return departureRule.allowsDeparture(quotaUsed, entryRules);
    }
}
