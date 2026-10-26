package ca.ulaval.glo4002.consulate.domain.dimensions;

public enum Dimension {

    SALARIA,
    BOUCANIA,
    HYLEE,
    NIMBE,
    NOCTAMBULIE,
    TESSELLE,
    INVALID;

    public static Dimension fromString(String value) {
        for (Dimension dimension : Dimension.values()) {
            if (dimension.toString().equalsIgnoreCase(value)) {
                return dimension;
            }
        }
        return Dimension.INVALID;
    }
}
