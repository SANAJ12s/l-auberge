package ca.ulaval.glo4002.consulate.domain;

import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneEntryType;

public enum Species {

    QUIDAM(LaneEntryType.PORTAL),
    PYROPHORE(LaneEntryType.PORTAL),
    PLANTAGENET(LaneEntryType.CURRENT),
    MERFOLK(LaneEntryType.CURRENT),
    MENHIR(LaneEntryType.CONVOY),
    INVALID(LaneEntryType.INVALID);

    private final LaneEntryType laneEntryType;

    Species(LaneEntryType laneEntryType) {
        this.laneEntryType = laneEntryType;
    }

    public LaneEntryType getLaneEntryType() {
        return laneEntryType;
    }

    public static Species fromString(String string) {
        for (Species species : Species.values()) {
            if (species.name().equalsIgnoreCase(string)) {
                return species;
            }
        }

        return INVALID;
    }
}
