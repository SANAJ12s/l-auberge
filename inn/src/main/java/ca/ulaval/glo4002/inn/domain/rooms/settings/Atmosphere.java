package ca.ulaval.glo4002.inn.domain.rooms.settings;

public enum Atmosphere {

    STANDARD,
    HUMID,
    INVALID;

    public static Atmosphere fromString(String value) {
        for (Atmosphere atmosphere : Atmosphere.values()) {
            if (atmosphere.toString().equalsIgnoreCase(value)) {
                return atmosphere;
            }
        }
        return Atmosphere.INVALID;
    }
}
