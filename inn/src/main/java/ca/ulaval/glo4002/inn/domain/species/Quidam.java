package ca.ulaval.glo4002.inn.domain.species;

import ca.ulaval.glo4002.inn.domain.rooms.settings.Atmosphere;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Gravity;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Requirements;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Temperature;

public class Quidam {

    private final Requirements requirements;

    public Quidam() {
        requirements = new Requirements(Atmosphere.STANDARD, Gravity.NORMAL, Temperature.TEMPERATE);
    }

}
