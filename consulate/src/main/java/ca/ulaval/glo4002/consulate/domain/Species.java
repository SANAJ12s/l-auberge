package ca.ulaval.glo4002.consulate.domain;

import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneEntryType;

public enum Species {

    QUIDAM,
    PYROPHORE,
    PLANTAGENET,
    ONDIN,
    MENHIR,
    INVALID;

    public LaneEntryType getLaneEntryType() {
        return switch (this) {
            case QUIDAM, PYROPHORE -> LaneEntryType.PORTAL;
            case PLANTAGENET, ONDIN -> LaneEntryType.CURRENT;
            case MENHIR -> LaneEntryType.CONVOY;
            case INVALID -> LaneEntryType.INVALID;
        };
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
