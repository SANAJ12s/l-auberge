package ca.ulaval.glo4002.inn.domain.staff.dispatch;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import ca.ulaval.glo4002.inn.domain.rooms.settings.Requirements;

public class HousekeepingAssignment {

    private final Set<Requirements> cleanedAmbiances = new LinkedHashSet<>();

    public void clean(Requirements requirements) {
        cleanedAmbiances.add(requirements);
    }

    public List<Requirements> cleanedAmbiances() {
        return List.copyOf(cleanedAmbiances);
    }
}
