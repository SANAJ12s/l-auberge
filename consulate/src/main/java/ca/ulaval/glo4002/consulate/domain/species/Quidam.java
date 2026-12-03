package ca.ulaval.glo4002.consulate.domain.species;

import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneEntryType;

public final class Quidam extends Species {

    public Quidam() {
        super(LaneEntryType.PORTAL);
    }

    @Override
    public SpeciesType type() {
        return SpeciesType.QUIDAM;
    }
}
