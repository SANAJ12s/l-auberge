package ca.ulaval.glo4002.inn.domain.travellers;

import java.util.List;

import ca.ulaval.glo4002.inn.domain.lastNightSummary.Cause;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.Departure;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.Serving;
import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.pantry.Pantry;
import ca.ulaval.glo4002.inn.domain.rooms.RoomNumber;
import ca.ulaval.glo4002.inn.domain.rooms.settings.RoomPackage;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Status;
import ca.ulaval.glo4002.inn.domain.travellers.stays.*;

public class Traveller {

    private ExistenceNumber existenceNumber;
    private TravellerName travellerName;
    private Species species;
    private TravellerMassKg travellerMassKg;
    private HomeDimension homeDimension;
    private Stays stays;
    private Departure departure;

    public Traveller(
            ExistenceNumber existenceNumber,
            TravellerName travellerName,
            Species species,
            TravellerMassKg travellerMassKg,
            HomeDimension homeDimension) {
        this.existenceNumber = existenceNumber;
        this.travellerName = travellerName;
        this.species = species;
        this.travellerMassKg = travellerMassKg;
        this.homeDimension = homeDimension;
        this.stays = new Stays();
        this.departure = new Departure(existenceNumber, Cause.STAY_COMPLETED);
    }

    public Traveller(
            ExistenceNumber existenceNumber,
            TravellerName travellerName,
            Species species,
            TravellerMassKg travellerMassKg,
            HomeDimension homeDimension,
            Stays stays) {
        this.existenceNumber = existenceNumber;
        this.travellerName = travellerName;
        this.species = species;
        this.travellerMassKg = travellerMassKg;
        this.homeDimension = homeDimension;
        this.stays = stays;
    }

    public void addStay(Stay stay) {
        stays.addStay(stay);
    }

    public ExistenceNumber getExistanceNumber() {
        return existenceNumber;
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

    public boolean occupiesARoom() {
        return stays.stream().anyMatch(Stay::isActive);
    }

    public RoomPackage getCurrentRoomPackage() {
        return stays.stream()
                .filter(Stay::isActive)
                .findFirst()
                .map(Stay::getRoomPackage)
                .orElse(null);
    }

    public Stay findStayStartingAt(int night) {
        return stays.stream()
                .filter(stay -> stay.startsAt(night))
                .findFirst()
                .orElse(null);
    }

    public Stay findStayEndingAt(int night) {
        return stays.stream()
                .filter(stay -> stay.endsAt(night))
                .findFirst()
                .orElse(null);
    }

    public Stay findStaySpentAt(int night) {
        return stays.stream()
                .filter(stay -> stay.hasSpentNight(night))
                .findFirst()
                .orElse(null);
    }

    public List<FoodType> findSuitableFoodTypes() {
        return species.getSuitableFoodTypes();
    }

    public int calculerPortion(int numberOfFoodTypes) {
        return (int) Math.ceil(Math.ceil((double) travellerMassKg.massKg() / 40) / numberOfFoodTypes);
    }

    public void serveTraveller(Pantry pantry, int night) {
        if (occupiesARoom()) {
            List<FoodType> suitableFoodTypes = findSuitableFoodTypes();
            int quantity = calculerPortion(suitableFoodTypes.size());
            for (FoodType foodType : suitableFoodTypes) {
                int receivedQuantity = pantry.sendFoodToOccupant(foodType, quantity);
                Serving serving = new Serving(existenceNumber, foodType, quantity, receivedQuantity);
                pantry.addServings(serving);
                if (quantity > receivedQuantity) {
                    finishStayEarly(night);
                }
            }
        }
    }

    public void resetDeparture() {
        departure = new Departure(existenceNumber, Cause.STAY_COMPLETED);
    }

    public void finishStayEarly(int night) {
        Stay stay = findStaySpentAt(night);
        if (stay != null) {
            boolean stayWasAlreadyCompletingTonight = stay.getLastNight().night() == night;
            stay.endStayEarly(night);
            if (!stayWasAlreadyCompletingTonight) {
                departure = new Departure(existenceNumber, Cause.UNDERFED);
            }
        }
    }

    public Departure getDeparture() {
        return departure;
    }
}
