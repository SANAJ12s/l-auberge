package ca.ulaval.glo4002.inn.domain.travellers;

import java.util.List;
import java.util.Optional;

import ca.ulaval.glo4002.inn.domain.lastNightSummary.Cause;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.Departure;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.Serving;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.Servings;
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
    private StayHistory stayHistory;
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
        this.stayHistory = new StayHistory();
        this.departure = new Departure(existenceNumber, Cause.STAY_COMPLETED);
    }

    public Traveller(
            ExistenceNumber existenceNumber,
            String travellerName,
            Species species,
            int travellerMassKg,
            HomeDimension homeDimension,
            StayHistory stayHistory,
            Departure departure) {
        this.existenceNumber = existenceNumber;
        this.travellerName = travellerName;
        this.species = species;
        this.travellerMassKg = travellerMassKg;
        this.homeDimension = homeDimension;
        this.stayHistory = stayHistory;
        this.departure = departure;
    }

    public void addStay(Stay stay) {
        stayHistory.addStay(stay);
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

    public StayHistory getStayHistory() {
        return stayHistory;
    }

    public boolean hasAlreadyBookedAStay() {
        return stayHistory.hasActiveOrBooked();
    }

    public boolean occupiesARoom() {
        return stayHistory.hasActive();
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
        return stayHistory.findCurrent();
    }

    public Stay findStayStartingAt(int night) {
        return stayHistory.findStartingAt(night);
    }

    public Stay findStayEndingAt(int night) {
        return stayHistory.findEndingAt(night);
    }

    public Stay findStaySpentAt(int night) {
        return stayHistory.findSpentAt(night);
    }

    public List<FoodType> findSuitableFoodTypes() {
        return species.getSuitableFoodTypes(); // déléguer à species !! a tout pour calculer portion
    }

    protected int calculateInitialPortion(int numberOfFoodTypes) {
        return (int) Math.ceil(Math.ceil((double) travellerMassKg / 40) / numberOfFoodTypes);
    }

    // potentiellement move régime ? objet portion par foodtype avec qte ?
    private StayFoodInfo getFoodPortion() {
        List<FoodType> suitableFoodTypes = findSuitableFoodTypes();
        int quantity = calculateInitialPortion(suitableFoodTypes.size());

        return null;
    }

    public void serveTraveller(Pantry pantry, int night, Servings servings) {
        Optional<Stay> stay = findCurrentStay();
        if (stay.isEmpty()) {
            return;
        }

        StayFoodInfo initial = getFoodPortion();
        StayFoodInfo current = stay.get().applyAmenities(initial);

        boolean mealSatisfied = takeMealFrom(pantry, servings, current);
        findStaySpentAt(night).recordMeal(mealSatisfied);

        if (!mealSatisfied) {
            finishStayEarly(night);
        }
    }

    private boolean takeMealFrom(Pantry pantry, Servings servings, StayFoodInfo currentFoodInfo) {
        boolean mealSatisfied = true;

        for (FoodType foodType : currentFoodInfo.chosenDiet()) {
            int receivedQuantity = pantry.sendFoodToOccupant(foodType, currentFoodInfo.appetite());
            servings.addServing(new Serving(existenceNumber, foodType, currentFoodInfo.appetite(), receivedQuantity));

            if (currentFoodInfo.appetite() > receivedQuantity) {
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
