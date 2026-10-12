package ca.ulaval.glo4002.inn.domain.travellers;

import ca.ulaval.glo4002.inn.domain.rooms.settings.Ambiance;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Atmosphere;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Gravity;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Temperature;

public enum Species {

    QUIDAM,
    PYROPHORE,
    PLANTAGENET,
    ONDIN,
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

    public Ambiance getSuitableAmbiance() {
        return switch (this) {
            case QUIDAM -> new Ambiance(Atmosphere.STANDARD, Gravity.NORMAL, Temperature.TEMPERATE);
            case PYROPHORE -> new Ambiance(Atmosphere.STANDARD, Gravity.NORMAL, Temperature.HOT);
            case PLANTAGENET -> new Ambiance(Atmosphere.HUMID, Gravity.NORMAL, Temperature.HOT);
            case ONDIN -> new Ambiance(Atmosphere.HUMID, Gravity.LIGHT, Temperature.COLD);
            case MENHIR -> new Ambiance(Atmosphere.STANDARD, Gravity.HEAVY, Temperature.COLD);
            case INVALID -> new Ambiance(Atmosphere.INVALID, Gravity.INVALID, Temperature.INVALID);
        };
    }
}
