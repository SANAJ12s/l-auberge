package ca.ulaval.glo4002.inn.domain.travellers.actions;

import ca.ulaval.glo4002.inn.domain.Action;
import ca.ulaval.glo4002.inn.domain.Inn;
import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.Amenity;

public record SubscribeAmenityAction(ExistenceNumber existenceNumber, Amenity amenity) implements Action {

    @Override
    public void execute(Inn inn) {
        inn.subscribeAmenity(existenceNumber, amenity);
    }
}
