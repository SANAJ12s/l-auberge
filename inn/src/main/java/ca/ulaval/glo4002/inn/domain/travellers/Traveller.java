package ca.ulaval.glo4002.inn.domain.travellers;

import java.util.List;
import java.util.Optional;

import ca.ulaval.glo4002.inn.domain.lastNightSummary.Cause;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.Departure;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.Servings;
import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.pantry.Pantry;
import ca.ulaval.glo4002.inn.domain.pantry.ServedMeal;
import ca.ulaval.glo4002.inn.domain.rooms.RoomNumber;
import ca.ulaval.glo4002.inn.domain.rooms.settings.RoomPackage;
import ca.ulaval.glo4002.inn.domain.species.Metamorph;
import ca.ulaval.glo4002.inn.domain.species.NonMetamorphableSpecies;
import ca.ulaval.glo4002.inn.domain.species.Species;
import ca.ulaval.glo4002.inn.domain.species.SpeciesType;
import ca.ulaval.glo4002.inn.domain.travellers.diet.Meal;
import ca.ulaval.glo4002.inn.domain.travellers.exceptions.StayNotFoundException;
import ca.ulaval.glo4002.inn.domain.travellers.stays.*;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.Amenity;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.rejections.AmenityRefusal;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.rejections.RejectedAmenities;

public class Traveller {

    private static final double KG_PER_PORTION = 40;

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

    public SpeciesType getSpeciesType() {
        return species.type();
    }

    public boolean isMetamorph() {
        return species.canMetamorph();
    }

    public SpeciesType getCurrentForm() {
        return species.currentForm();
    }

    public ExistenceNumber getCopiedFrom() {
        return species.copiedFrom();
    }

    public void metamorphInto(Traveller model) {
        species.metamorphInto(model.species.formToCopy(model.existenceNumber));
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

    public void subscribeAmenity(Amenity amenity, int night, RejectedAmenities rejectedAmenities) {
        Optional<Stay> currentStay = findCurrentStay();
        if (currentStay.isEmpty()) {
            rejectedAmenities.reject(existenceNumber, amenity.type(), night, AmenityRefusal.STAY_NOT_ONGOING);
            return;
        }

        currentStay.get().subscribeAmenity(amenity, night);
    }

    public StayBreakdown breakdownStay(int currentNight) {
        return findCurrentStay()
                .map(stay -> stay.breakdown(existenceNumber, baseMeal(), currentNight))
                .orElseThrow(() -> new StayNotFoundException(existenceNumber.value()));
    }

    public int demandFor(FoodType foodType, int night) {
        return mealAt(night).demandFor(foodType);
    }

    public void serveTraveller(Pantry pantry, int night, Servings servings) {
        if (!occupiesARoom()) {
            return;
        }

        ServedMeal servedMeal = pantry.serveMeal(mealAt(night).portions());
        servings.record(existenceNumber, servedMeal);
        findStaySpentAt(night).recordMeal(servedMeal.isSatisfied());

        if (!servedMeal.isSatisfied()) {
            finishStayEarly(night);
        }
    }

    private Meal mealAt(int night) {
        return findStaySpentAt(night).applyAmenities(night, baseMeal());
    }

    private Meal baseMeal() {
        return species.mealFor(baseAppetite());
    }

    private int baseAppetite() {
        return (int) Math.ceil(travellerMassKg / KG_PER_PORTION);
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

    // vérifier si ok ou pas avec TDA vvv 🔽 🤔

    public boolean hasActiveStay() {
        return stayHistory.hasActive();
    }

    public boolean isAMetamorph() {
        return species.type() == SpeciesType.METAMORPH;
    }

    public void transform(Traveller target) {
        if (target != null) {
            species.transform(
                    (NonMetamorphableSpecies) target.species,
                    target.existenceNumber
            );
        }
    }
}
