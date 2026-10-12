package ca.ulaval.glo4002.inn.domain.rooms.settings;

public enum Gravity {

    LIGHT,
    NORMAL,
    HEAVY,
    INVALID;

    public static Gravity fromString(String value) {
        for (Gravity gravity : Gravity.values()) {
            if (gravity.toString().equalsIgnoreCase(value)) {
                return gravity;
            }
        }
        return Gravity.INVALID;
    }
}
