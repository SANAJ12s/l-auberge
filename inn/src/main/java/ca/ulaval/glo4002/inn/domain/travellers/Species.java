package ca.ulaval.glo4002.inn.domain.travellers;

public enum Species {

    QUIDAM,
    PYROPHORE,
    PLANTAGENET,
    MERFOLK,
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
}
