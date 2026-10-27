package ca.ulaval.glo4002.consulate.domain.dimensions;

public enum HomeDimension {

    SALARIA,
    BOUCANIA,
    HYLEE,
    NIMBE,
    NOCTAMBULIE,
    TESSELLE,
    INVALID;

    public static HomeDimension fromString(String value) {
        for (HomeDimension homeDimension : HomeDimension.values()) {
            if (homeDimension.toString().equalsIgnoreCase(value)) {
                return homeDimension;
            }
        }
        return HomeDimension.INVALID;
    }
}
