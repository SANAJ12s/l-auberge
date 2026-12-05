package ca.ulaval.glo4002.consulate.domain.species;

import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneEntryType;

public abstract class Species {

    private final LaneEntryType laneEntryType;

    protected Species(LaneEntryType type) {
        this.laneEntryType = type;
    }

    protected Species(Species other) {
        this(other.laneEntryType);
    }

    public abstract SpeciesType type();

    public LaneEntryType getLaneEntryType() {
        return laneEntryType;
    }

    @Override
    public boolean equals(Object o) {
        Species species = (Species) o;
        return type().equals(species.type());
    }

    @Override
    public int hashCode() {
        return type().hashCode();
    }
}
