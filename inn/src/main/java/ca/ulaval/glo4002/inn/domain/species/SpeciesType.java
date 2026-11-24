package ca.ulaval.glo4002.inn.domain.species;

public enum SpeciesType {

    QUIDAM,
    PYROPHORE,
    PLANTAGENET,
    MERFOLK,
    MENHIR,
    METAMORPHE;

    public static SpeciesType fromString(String value) {
        for (SpeciesType type : values()) {
            if (type.name().equalsIgnoreCase(value)) {
                return type;
            }
        }
        return null;
    }
}
