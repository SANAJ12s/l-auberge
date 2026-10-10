package ca.ulaval.glo4002.inn.domain.travellers.actions;

import ca.ulaval.glo4002.inn.domain.Action;
import ca.ulaval.glo4002.inn.domain.ActionContext;
import ca.ulaval.glo4002.inn.domain.travellers.Traveller;
import ca.ulaval.glo4002.inn.domain.travellers.stays.Stay;

public record TravellerConfiguration(Traveller traveller, Stay stay) implements Action {

    @Override
    public void execute(ActionContext context) {
        context.travellers().findOrCreateTraveller(traveller).addStay(stay);
    }
}
