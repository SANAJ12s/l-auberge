package ca.ulaval.glo4002.inn.domain.travellers.stays;

import java.math.BigDecimal;
import java.util.List;

import ca.ulaval.glo4002.inn.domain.Piece;
import ca.ulaval.glo4002.inn.domain.rooms.RoomNumber;
import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.diet.Meal;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.Amenities;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.Amenity;
import ca.ulaval.glo4002.inn.domain.travellers.stays.states.BookedState;
import ca.ulaval.glo4002.inn.domain.travellers.stays.states.RefusedState;
import ca.ulaval.glo4002.inn.domain.travellers.stays.states.StayState;

public class Stay {

    private static final RoomNumber NO_ROOM = null;
    private static final Boolean NO_MEAL_SERVED_YET = null;

    private final Reservation reservation;
    private StayState state;
    private RoomNumber roomNumber;
    private Piece totalBilledAmount;
    private Boolean lastMealSatisfied;
    private final Amenities amenities;

    public Stay(Reservation reservation, StayState state, RoomNumber roomNumber) {
        this(reservation, state, roomNumber, new Piece(BigDecimal.ZERO), NO_MEAL_SERVED_YET, List.of());
    }

    public Stay(Reservation reservation, StayState state, RoomNumber roomNumber, Piece totalBilledAmount,
            Boolean lastMealSatisfied, List<Amenity> amenities) {
        this.reservation = reservation;
        this.state = state;
        this.roomNumber = roomNumber;
        this.totalBilledAmount = totalBilledAmount;
        this.lastMealSatisfied = lastMealSatisfied;
        this.amenities = new Amenities(amenities);
    }

    public static Stay booked(Reservation reservation, RoomNumber roomNumber) {
        return new Stay(reservation, new BookedState(reservation.period()), roomNumber);
    }

    public static Stay refused(Reservation reservation, StayRefusal refusalReason) {
        return new Stay(reservation, new RefusedState(refusalReason), NO_ROOM);
    }

    public Stay copy() {
        return new Stay(reservation, state, roomNumber, totalBilledAmount, lastMealSatisfied,
                amenities.getAmenities());
    }

    public void activate() {
        state = state.activate();
    }

    public void end() {
        state = state.end();
    }

    public void endStayEarly(int night) {
        state = state.endEarlyAt(night);
    }

    public void moveTo(RoomNumber newRoom) {
        if (state.isCurrent()) {
            roomNumber = newRoom;
        }
    }

    public boolean isActive() {
        return state.occupiesRoom();
    }

    public boolean isActiveOrBooked() {
        return state.isCurrent();
    }

    public boolean startsAt(int night) {
        return state.startsAt(night);
    }

    public boolean endsAt(int night) {
        return state.endsAt(night);
    }

    public boolean isLastNight(int night) {
        return state.isLastNight(night);
    }

    public boolean hasSpentNight(int night) {
        return state.hasSpentNight(night);
    }

    public void addNightlyFeeToBilledAmount(int night) {
        totalBilledAmount = totalBilledAmount.add(nightlyRateAt(night));
    }

    public void recordMeal(boolean satisfied) {
        lastMealSatisfied = satisfied;
    }

    public void subscribeAmenity(Amenity amenity, int executionNight) {
        amenity.takeEffectFrom(state.nightAmenitiesTakeEffectFrom(executionNight));
        amenities.subscribe(amenity);
    }

    public StayBreakdown breakdown(ExistenceNumber existenceNumber, Meal baseMeal, int currentNight) {
        int night = state.nightAmenitiesTakeEffectFrom(currentNight);
        Meal finalMeal = amenities.applyAmenities(night, baseMeal);
        return new StayBreakdown(existenceNumber, isPrivateRoom(), baseMeal.appetite(), getBaseNightlyRate(),
                amenities.types(), finalMeal.appetite(), nightlyRateAt(night), finalMeal.portions());
    }

    public Meal applyAmenities(int night, Meal initialMeal) {
        return amenities.applyAmenities(night, initialMeal);
    }

    private Piece nightlyRateAt(int night) {
        return amenities.applyPricing(night, getBaseNightlyRate());
    }

    public Piece getBaseNightlyRate() {
        return reservation.baseNightlyRate();
    }

    public boolean isPrivateRoom() {
        return reservation.privateRoom();
    }

    public RoomPackage getRoomPackage() {
        return reservation.roomPackage();
    }

    public int getStayDuration() {
        return reservation.stayDuration();
    }

    public int getReservedAtNight() {
        return reservation.reservedAtNight();
    }

    public Status getStatus() {
        return state.status();
    }

    public Integer getFirstNight() {
        return state.firstNight();
    }

    public Integer getLastNight() {
        return state.lastNight();
    }

    public StayRefusal getRefusalReason() {
        return state.refusalReason();
    }

    public RoomNumber getRoomNumber() {
        return roomNumber;
    }

    public Piece getTotalBilledAmount() {
        return totalBilledAmount;
    }

    public Boolean getLastMealSatisfied() {
        return lastMealSatisfied;
    }

    public List<Amenity> getAmenities() {
        return amenities.getAmenities();
    }
}
