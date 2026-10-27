package ca.ulaval.glo4002.consulate.domain.dimensions.lanes;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Set;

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

    public void putLanes(List<Lane> lanes) {
        HashMap<LaneEntryType, Lane> newLanes = new HashMap<>();
        lanes.forEach(lane -> newLanes.put(lane.getLaneEntryType(), lane));

        closeOmittedLanes(newLanes.keySet());

        putAll(newLanes);
    }

    private void closeOmittedLanes(Set<LaneEntryType> newEntryTypes) {
        this.entrySet()
                .stream()
                .filter(entry -> !newEntryTypes.contains(entry.getKey()))
                .forEach(entry -> entry.getValue().closeLane());
    }

    public Lane findValidLaneFor(Species species) {
        Lane lane = this.get(species.toLaneEntryType());
        if (lane.isOpen()) {
            return lane;
        } else {
            return null;
        }
    }
}
