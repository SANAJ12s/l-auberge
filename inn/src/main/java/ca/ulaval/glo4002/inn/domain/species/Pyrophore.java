package ca.ulaval.glo4002.inn.domain.species;

import ca.ulaval.glo4002.inn.domain.rooms.settings.Atmosphere;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Gravity;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Requirements;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Temperature;

public class Pyrophore {

    private final Requirements requirements;

    public Pyrophore() {
        requirements = new Requirements(Atmosphere.STANDARD, Gravity.NORMAL, Temperature.HOT);
    }

}
