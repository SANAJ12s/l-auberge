package ca.ulaval.glo4002.consulate.domain.dimensions.lanes;

import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import ca.ulaval.glo4002.consulate.domain.Piece;
import ca.ulaval.glo4002.consulate.domain.dimensions.HomeDimension;
import ca.ulaval.glo4002.consulate.domain.files.PassageFileArchive;

public class LaneStation {

    private final Map<LaneEntryType, Lane> lanes = new EnumMap<>(LaneEntryType.class);

    public LaneStation() {
        setupDefaultLanes();
    }

    public LaneStation(List<Lane> lanes) {
        for (Lane lane : lanes) {
            this.lanes.put(lane.getLaneEntryType(), lane);
        }
    }

    private void setupDefaultLanes() {
        for (LaneEntryType laneType : LaneEntryType.values()) {
            if (laneType != null) {
                Lane lane = new Lane(
                        laneType,
                        new EntryRules(0, new Piece(BigDecimal.ZERO)));
                lane.closeLane();
                lanes.put(laneType, lane);
            }
        }
    }

    public LaneStation copy() {
        return new LaneStation(lanes.values().stream().map(Lane::copy).toList());
    }

    public List<Lane> getLanes() {
        return lanes.values()
                .stream()
                .map(Lane::copy)
                .toList();
    }

    public List<Lane> getOpenLanes() {
        return lanes.values()
                .stream()
                .filter(Lane::isOpen)
                .map(Lane::copy)
                .toList();
    }

    public void updateLaneRules(List<Lane> submittedLanes) {
        for (Lane submittedLane : submittedLanes) {
            Lane existingLane = lanes.get(submittedLane.getLaneEntryType());

            existingLane.updateRules(submittedLane.getEntryRules());
        }

        closeOmittedLanes(submittedLanes);
    }

    private void closeOmittedLanes(List<Lane> submittedLanes) {
        lanes.entrySet()
                .stream()
                .filter(entry -> submittedLanes.stream()
                        .noneMatch(lane -> lane.getLaneEntryType() == entry.getKey()))
                .forEach(entry -> entry.getValue().closeLane());
    }

    public void updateWaitingTravellers(HomeDimension dimension, PassageFileArchive passageFileArchive) {
        lanes.values().forEach(lane -> lane.updateWaitingTravellers(dimension, passageFileArchive));
    }
}
