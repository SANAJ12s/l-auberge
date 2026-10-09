package ca.ulaval.glo4002.inn.domain.travellers;

import ca.ulaval.glo4002.inn.domain.travellers.stays.Stay;
import ca.ulaval.glo4002.inn.domain.travellers.stays.Stays;

public class Traveller {
    ExistanceNumber existanceNumber;
    TravellerName travellerName;
    Species species;
    HomeDimension homeDimension;
    Stays stays;

    public Traveller(
            ExistanceNumber existanceNumber,
            TravellerName travellerName,
            Species species,
            HomeDimension homeDimension
    ) {
        this.existanceNumber = existanceNumber;
        this.travellerName = travellerName;
        this.species = species;
        this.homeDimension = homeDimension;
        this.stays = new Stays();
    }

    public void addStay(Stay stay) {
        stays.addStay(stay);
    }
}
