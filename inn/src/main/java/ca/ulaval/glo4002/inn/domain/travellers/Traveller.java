package ca.ulaval.glo4002.inn.domain.travellers;

import ca.ulaval.glo4002.inn.domain.rooms.settings.Status;
import ca.ulaval.glo4002.inn.domain.travellers.stays.Stay;
import ca.ulaval.glo4002.inn.domain.travellers.stays.Stays;

public class Traveller {

    private ExistanceNumber existanceNumber;
    private TravellerName travellerName;
    private Species species;
    private TravellerMassKg travellerMassKg;
    private HomeDimension homeDimension;
    private Stays stays;

    public Traveller(
            ExistanceNumber existanceNumber,
            TravellerName travellerName,
            Species species,
            TravellerMassKg travellerMassKg,
            HomeDimension homeDimension) {
        this.existanceNumber = existanceNumber;
        this.travellerName = travellerName;
        this.species = species;
        this.travellerMassKg = travellerMassKg;
        this.homeDimension = homeDimension;
        this.stays = new Stays();
    }

    public Traveller(
            ExistanceNumber existanceNumber,
            TravellerName travellerName,
            Species species,
            TravellerMassKg travellerMassKg,
            HomeDimension homeDimension,
            Stays stays) {
        this.existanceNumber = existanceNumber;
        this.travellerName = travellerName;
        this.species = species;
        this.travellerMassKg = travellerMassKg;
        this.homeDimension = homeDimension;
        this.stays = stays;
    }

    public void addStay(Stay stay) {
        stays.addStay(stay);
    }

    public ExistanceNumber getExistanceNumber() {
        return existanceNumber;
    }

    public TravellerName getTravellerName() {
        return travellerName;
    }

    public Species getSpecies() {
        return species;
    }

    public TravellerMassKg getTravellerMassKg() {
        return travellerMassKg;
    }

    public HomeDimension getHomeDimension() {
        return homeDimension;
    }

    public Stays getStays() {
        return stays;
    }

    public boolean hasAlreadyBookedAStay() {
        return stays.stream().anyMatch(Stay::isActiveOrBooked);
    }

    public Stay findBookedStay() {
        return stays.stream()
                .filter(Stay::isBooked)
                .findFirst()
                .orElse(null);
    }

    public Stay findExpiringStay(int currentNight) {
        return stays.stream()
                .filter(Stay::isActive)
                .filter(stay -> stay.hasExpired(currentNight))
                .findFirst()
                .orElse(null);
    }

    public Stay findActiveStay() {
        return stays.stream()
                .filter(Stay::isActive)
                .findFirst()
                .orElse(null);
    }
}
