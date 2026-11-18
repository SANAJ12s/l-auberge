package ca.ulaval.glo4002.inn.domain.species;

import ca.ulaval.glo4002.inn.domain.rooms.settings.Atmosphere;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Gravity;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Requirements;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Temperature;

public class Merfolk {

    private final Requirements requirements;

    public Merfolk() {
        requirements = new Requirements(Atmosphere.HUMID, Gravity.LIGHT, Temperature.COLD);
    }

}
