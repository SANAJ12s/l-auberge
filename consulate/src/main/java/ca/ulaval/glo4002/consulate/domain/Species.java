package ca.ulaval.glo4002.consulate.domain;

import java.util.List;

import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneEntryType;

public abstract class Species {

    public static final Species QUIDAM = new Quidam();
    public static final Species PYROPHORE = new Pyrophore();
    public static final Species PLANTAGENET = new Plantagenet();
    public static final Species MERFOLK = new Merfolk();
    public static final Species MENHIR = new Menhir();

    private static final List<Species> VALUES = List.of(QUIDAM, PYROPHORE, PLANTAGENET, MERFOLK, MENHIR);

    private final String name;

    Species(String name) {
        this.name = name;
    }

    public abstract LaneEntryType getLaneEntryType();

    public static Species fromString(String string) {
        for (Species species : VALUES) {
            if (species.name().equalsIgnoreCase(string)) {
                return species;
            }
        }
        return null;
    }

    public static Species valueOf(String name) {
        if (name == null) {
            throw new NullPointerException("Name is null");
        }
        for (Species species : VALUES) {
            if (species.name().equals(name)) {
                return species;
            }
        }
        throw new IllegalArgumentException("No enum constant " + Species.class.getCanonicalName() + "." + name);
    }

    public final String name() {
        return name;
    }

    @Override
    public String toString() {
        return name;
    }
}
