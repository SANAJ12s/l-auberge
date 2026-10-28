package ca.ulaval.glo4002.inn.domain.travellers;

import java.util.List;
import java.util.Optional;

import ca.ulaval.glo4002.inn.domain.lastNightSummary.Cause;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.Departure;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.Serving;
import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.pantry.Pantry;
import ca.ulaval.glo4002.inn.domain.rooms.RoomNumber;
import ca.ulaval.glo4002.inn.domain.rooms.settings.RoomPackage;
import ca.ulaval.glo4002.inn.domain.travellers.stays.*;

public class Traveller {

    private ExistenceNumber existenceNumber;
    private String travellerName;
    private Species species;
    private int travellerMassKg;
    private HomeDimension homeDimension;
    private Stays stays;
    private Departure departure;

    public Traveller(
            ExistenceNumber existenceNumber,
            String travellerName,
            Species species,
            int travellerMassKg,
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
            String travellerName,
            Species species,
            int travellerMassKg,
            HomeDimension homeDimension,
            Stays stays,
            Departure departure) {
        this.existenceNumber = existenceNumber;
        this.travellerName = travellerName;
        this.species = species;
        this.travellerMassKg = travellerMassKg;
        this.homeDimension = homeDimension;
        this.stays = stays;
        this.departure = departure;
    }

    public void addStay(Stay stay) {
        stays.addStay(stay);
    }

    public ExistenceNumber getExistenceNumber() {
        return existenceNumber;
    }

    public String getTravellerName() {
        return travellerName;
    }

    public Species getSpecies() {
        return species;
    }

    public int getTravellerMassKg() {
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
        return findCurrentStay()
                .map(Stay::getRoomPackage)
                .orElse(null);
    }

    public RoomNumber getCurrentRoomNumber() {
        return findCurrentStay()
                .map(Stay::getRoomNumber)
                .orElse(null);
    }

    public Boolean getLastMealSatisfied() {
        return findCurrentStay()
                .map(Stay::getLastMealSatisfied)
                .orElse(null);
    }

    private Optional<Stay> findCurrentStay() {
        return stays.stream()
                .filter(Stay::isActiveOrBooked)
                .findFirst();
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
        return (int) Math.ceil(Math.ceil((double) travellerMassKg / 40) / numberOfFoodTypes);
    }

    public void serveTraveller(Pantry pantry, int night) {
        if (!occupiesARoom()) {
            return;
        }

        boolean mealSatisfied = takeMealFrom(pantry);
        findStaySpentAt(night).recordMeal(mealSatisfied);
        if (!mealSatisfied) {
            finishStayEarly(night);
        }
    }

    private boolean takeMealFrom(Pantry pantry) {
        List<FoodType> suitableFoodTypes = findSuitableFoodTypes();
        int quantity = calculerPortion(suitableFoodTypes.size());
        boolean mealSatisfied = true;
        for (FoodType foodType : suitableFoodTypes) {
            int receivedQuantity = pantry.sendFoodToOccupant(foodType, quantity);
            Serving serving = new Serving(existenceNumber, foodType, quantity, receivedQuantity);
            pantry.addServings(serving);
            if (quantity > receivedQuantity) {
                mealSatisfied = false;
            }
        }
        return mealSatisfied;
    }

    public void resetDeparture() {
        departure = new Departure(existenceNumber, Cause.STAY_COMPLETED);
    }

    public void finishStayEarly(int night) {
        Stay stay = findStaySpentAt(night);
        if (stay != null) {
            boolean stayWasAlreadyCompletingTonight = stay.getLastNight() == night;
            stay.endStayEarly(night);
            if (!stayWasAlreadyCompletingTonight) {
                departure = new Departure(existenceNumber, Cause.UNDERFED);
            }
        }
    }

    public Departure getDeparture() {
        return departure;
    }

    public void leaveDisgusted(int night) {
        Stay stay = findStaySpentAt(night);
        if (stay == null || stay.getLastNight() == night) {
            return;
        }
        stay.endStayEarly(night);
        departure = new Departure(existenceNumber, Cause.DISGUSTED);
    }
}
