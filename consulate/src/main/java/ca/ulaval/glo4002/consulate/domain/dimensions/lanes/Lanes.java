package ca.ulaval.glo4002.consulate.domain.dimensions.lanes;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;

import ca.ulaval.glo4002.consulate.domain.Piece;

public class Lanes extends HashMap<LaneEntryType, Lane> {

    public Lanes() {
        setupDefaultLanes();
    }

    public Lanes(List<Lane> lanes) {
        for (Lane lane : lanes) {
            put(lane.getLaneEntryType(), lane);
        }
    }

    private void setupDefaultLanes() {
        for (LaneEntryType laneType : LaneEntryType.values()) {
            if (laneType != LaneEntryType.INVALID) {
                Lane lane = new Lane(
                        laneType,
                        new EntryRules(0, new Piece(BigDecimal.ZERO)));
                lane.closeLane();
                put(laneType, lane);
            }
        }
    }

    public Lanes copy() {
        return new Lanes(values().stream().map(Lane::copy).toList());
    }

    public void putLanes(List<Lane> lanes) {
        for (Lane lane : lanes) {
            put(lane.getLaneEntryType(), lane);
        }
    }

    public Lane getByLaneEntryType(LaneEntryType laneEntryType) {
        return get(laneEntryType);
    }

    public void updateLaneRules(List<Lane> submittedLanes) {
        for (Lane submittedLane : submittedLanes) {
            Lane existingLane = get(submittedLane.getLaneEntryType());

            existingLane.updateRules(
                    submittedLane.getEntryRules().getEntryQuota(),
                    submittedLane.getEntryRules().getCrossingFee());
        }

        closeOmittedLanes(submittedLanes);
    }

    private void closeOmittedLanes(List<Lane> lanes) {
        entrySet().stream()
                .filter(entry -> lanes.stream()
                        .noneMatch(lane -> lane.getLaneEntryType() == entry.getKey()))
                .forEach(entry -> entry.getValue().closeLane());
    }

    public void setWaitingTravellerToLaneOfEntryType(LaneEntryType laneEntryType, int amount) {
        getByLaneEntryType(laneEntryType).setWaitingTravellers(amount);
    }
}
