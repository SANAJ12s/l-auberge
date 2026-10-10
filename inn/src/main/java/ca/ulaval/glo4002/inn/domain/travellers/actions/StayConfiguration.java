package ca.ulaval.glo4002.inn.domain.travellers.actions;

import ca.ulaval.glo4002.inn.domain.Action;
import ca.ulaval.glo4002.inn.domain.ActionContext;
import ca.ulaval.glo4002.inn.domain.travellers.stays.Stay;

public record StayConfiguration(Stay stay) implements Action {

    @Override
    public void execute(ActionContext context) {
        // TODO affect a room with the stay to put in Stay (maybe also add occupant in
        // here)
    }
}
