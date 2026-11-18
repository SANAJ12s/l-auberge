package ca.ulaval.glo4002.inn.domain.species;

import ca.ulaval.glo4002.inn.domain.rooms.settings.Atmosphere;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Gravity;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Requirements;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Temperature;

public class Plantagenet {

    private final Requirements requirements;

    public Plantagenet() {
        requirements = new Requirements(Atmosphere.HUMID, Gravity.NORMAL, Temperature.HOT);
    }

}
