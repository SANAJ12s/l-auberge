package ca.ulaval.glo4002.consulate.domain.dimensions.lanes;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;

import ca.ulaval.glo4002.consulate.domain.Species;

public class Lanes extends HashMap<LaneEntryType, Lane> {

    public Lanes() {
        setupDefaultLanes();
    }

    private void setupDefaultLanes() {
        for (LaneEntryType laneType : LaneEntryType.values()) {
            if (laneType != LaneEntryType.INVALID) {
                Lane lane = new Lane(laneType, new EntryRules(0, new BigDecimal(0.00)));
                lane.closeLane();
                this.put(laneType, lane);
            }
        }
    }

    public Lanes copy() {
        Lanes copy = new Lanes();
        forEach((laneEntryType, lane) -> copy.put(laneEntryType, lane.copy()));
        return copy;
    }

    public void putLanes(List<Lane> lanes) {
        HashMap<LaneEntryType, Lane> newLanes = new HashMap<>();
        lanes.forEach(lane -> newLanes.put(lane.getLaneEntryType(), lane));
        putAll(newLanes);
    }

    public void updateLaneRules(List<Lane> lanes) {
        for (Lane lane : lanes) {
            this.get(lane.getLaneEntryType())
                    .updateRules(lane.getEntryRules().getEntryQuota(),
                            lane.getEntryRules().getCrossingFee());
        }

        closeOmittedLanes(lanes);
    }

    private void closeOmittedLanes(List<Lane> lanes) {
        this.entrySet()
                .stream()
                .filter(entry -> lanes.stream()
                        .noneMatch(lane -> lane.getLaneEntryType() == entry.getKey()))
                .forEach(entry -> entry.getValue().closeLane());
    }

    public Lane findValidLaneFor(Species species) {
        Lane lane = this.get(species.getLaneEntryType());
        if (lane.isOpen()) {
            return lane;
        } else {
            return null;
        }
    }
}
