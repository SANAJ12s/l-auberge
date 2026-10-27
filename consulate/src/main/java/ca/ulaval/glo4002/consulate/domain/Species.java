package ca.ulaval.glo4002.consulate.domain;

import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneEntryType;

public enum Species {

    QUIDAM,
    PYROPHORE,
    PLANTAGENET,
    ONDIN,
    MENHIR,
    INVALID;

    public static Species fromString(String value) {
        for (Species species : Species.values()) {
            if (species.toString().equalsIgnoreCase(value)) {
                return species;
            }
        }
        return Species.INVALID;
    }

    public LaneEntryType toLaneEntryType() {
        switch (this) {
            case QUIDAM, PYROPHORE :
                return LaneEntryType.PORTAL;
            case PLANTAGENET, ONDIN :
                return LaneEntryType.CURRENT;
            case MENHIR :
                return LaneEntryType.CONVOY;
        }

        return LaneEntryType.INVALID;
    }

}
