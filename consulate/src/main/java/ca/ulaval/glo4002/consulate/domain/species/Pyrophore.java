package ca.ulaval.glo4002.consulate.domain.species;

import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneEntryType;

public final class Pyrophore extends Species {

    public Pyrophore() {
        super(LaneEntryType.PORTAL);
    }

    @Override
    public SpeciesType type() {
        return SpeciesType.PYROPHORE;
    }
}
