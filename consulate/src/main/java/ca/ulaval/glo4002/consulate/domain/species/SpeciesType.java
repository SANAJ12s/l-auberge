package ca.ulaval.glo4002.consulate.domain.species;

public enum SpeciesType {

    QUIDAM,
    PYROPHORE,
    PLANTAGENET,
    MERFOLK,
    MENHIR;

    public static SpeciesType fromString(String string) {
        for (SpeciesType species : SpeciesType.values()) {
            if (species.name().equalsIgnoreCase(string)) {
                return species;
            }
        }
        return null;
    }
}
