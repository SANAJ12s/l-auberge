package ca.ulaval.glo4002.inn.domain.rooms.settings;

public enum Temperature {

    COLD,
    TEMPERATE,
    HOT,
    INVALID;

    public static Temperature fromString(String value) {
        for (Temperature temperature : Temperature.values()) {
            if (temperature.toString().equalsIgnoreCase(value)) {
                return temperature;
            }
        }
        return Temperature.INVALID;
    }
}
