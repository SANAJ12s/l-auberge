package ca.ulaval.glo4002.inn.domain.travellers.stays;

import java.math.BigDecimal;
import java.util.List;

import ca.ulaval.glo4002.inn.domain.Piece;
import ca.ulaval.glo4002.inn.domain.rooms.RoomNumber;
import ca.ulaval.glo4002.inn.domain.rooms.settings.RoomPackage;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Status;
import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.diet.Meal;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.Amenities;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.Amenity;

public class Stay {

    private static final BigDecimal PRIVATE_ROOM_RATE_MULTIPLIER = BigDecimal.valueOf(4);

    private final boolean privateRoom;
    private Status status;
    private int reservedAtNight;
    private RoomPackage roomPackage;
    private int stayDuration;
    private RoomNumber roomNumber;
    private Integer firstNight;
    private Integer lastNight;
    private StayRefusal refusalReason;
    private Piece totalBilledAmount;
    private Boolean lastMealSatisfied;
    private Amenities amenities;

    public Stay(Status status, int reservedAtNight, RoomPackage roomPackage,
                int stayDuration, RoomNumber roomNumber, StayRefusal refusalReason) {
        this(status, reservedAtNight, roomPackage, stayDuration, roomNumber, refusalReason, false);
    }

    public Stay(Status status, int reservedAtNight, RoomPackage roomPackage,
                int stayDuration, RoomNumber roomNumber, StayRefusal refusalReason, boolean privateRoom) {
        this.privateRoom = privateRoom;
        this.status = status;
        this.reservedAtNight = reservedAtNight;
        this.roomPackage = roomPackage;
        this.stayDuration = stayDuration;
        this.roomNumber = roomNumber;

        this.firstNight = findFirstNight();
        this.lastNight = findLastNight();

        this.refusalReason = refusalReason;
        this.totalBilledAmount = new Piece(BigDecimal.ZERO);
        this.amenities = new Amenities(List.of());
    }

    public Stay(Status status, int reservedAtNight, RoomPackage roomPackage, int stayDuration, RoomNumber roomNumber,
                Integer firstNight, Integer lastNight, StayRefusal refusalReason, Piece totalBilledAmount,
                Boolean lastMealSatisfied, List<Amenity> amenities, boolean privateRoom) {
        this.privateRoom = privateRoom;
        this.status = status;
        this.reservedAtNight = reservedAtNight;
        this.roomPackage = roomPackage;
        this.stayDuration = stayDuration;
        this.roomNumber = roomNumber;
        this.firstNight = firstNight;
        this.lastNight = lastNight;
        this.refusalReason = refusalReason;
        this.totalBilledAmount = totalBilledAmount;
        this.lastMealSatisfied = lastMealSatisfied;
        this.amenities = new Amenities(amenities);
    }

    public void addNightlyFeeToBilledAmount(int night) {
        totalBilledAmount = totalBilledAmount.add(nightlyRateAt(night));
    }

    public Piece getBaseNightlyRate() {
        Piece packageRate = roomPackage.getPiecesPerNight();
        return privateRoom ? packageRate.multiply(PRIVATE_ROOM_RATE_MULTIPLIER) : packageRate;
    }

    public boolean isPrivateRoom() {
        return privateRoom;
    }

    public void activate() {
        status = Status.ACTIVE;
    }

    public void end() {
        status = Status.ENDED;
    }

    public RoomNumber getRoomNumber() {
        return roomNumber;
    }

    public Piece getTotalBilledAmount() {
        return totalBilledAmount;
    }

    public StayRefusal getRefusalReason() {
        return refusalReason;
    }

    public void setRoomNumber(RoomNumber roomNumber) {
        this.roomNumber = roomNumber;
    }

    public Status getStatus() {
        return status;
    }

    public RoomPackage getRoomPackage() {
        return roomPackage;
    }

    public int getStayDuration() {
        return stayDuration;
    }

    public int getReservedAtNight() {
        return reservedAtNight;
    }

    public Integer getFirstNight() {
        return firstNight;
    }

    public Integer getLastNight() {
        return lastNight;
    }

    private Integer findFirstNight() {
        if (status == Status.REFUSED) {
            return null;
        } else {
            return reservedAtNight + 1;
        }
    }

    private Integer findLastNight() {
        if (status == Status.REFUSED) {
            return null;
        } else {
            return firstNight + stayDuration - 1;
        }
    }

    public boolean isActive() {
        return status == Status.ACTIVE;
    }

    public boolean isBooked() {
        return status == Status.BOOKED;
    }

    public boolean isActiveOrBooked() {
        return isActive() || isBooked();
    }

    public boolean startsAt(int night) {
        return isBooked() && firstNight == night;
    }

    public boolean endsAt(int night) {
        return isActive() && lastNight <= night;
    }

    public boolean hasSpentNight(int night) {
        return (isActive() || isEnded()) && firstNight <= night && night <= lastNight;
    }

    private boolean isEnded() {
        return status == Status.ENDED;
    }

    public void endStayEarly(int night) {
        lastNight = night;
    }

    public void recordMeal(boolean satisfied) {
        lastMealSatisfied = satisfied;
    }

    public Boolean getLastMealSatisfied() {
        return lastMealSatisfied;
    }

    public void subscribeAmenity(Amenity amenity, int executionNight) {
        amenity.takeEffectFrom(nightAmenitiesTakeEffectFrom(executionNight));
        amenities.subscribe(amenity);
    }

    public StayBreakdown breakdown(ExistenceNumber existenceNumber, Meal baseMeal, int currentNight) {
        int night = nightAmenitiesTakeEffectFrom(currentNight);
        Meal finalMeal = amenities.applyAmenities(night, baseMeal);
        return new StayBreakdown(existenceNumber, privateRoom, baseMeal.appetite(), getBaseNightlyRate(),
                amenities.types(), finalMeal.appetite(), nightlyRateAt(night), finalMeal.portions());
    }

    private Piece nightlyRateAt(int night) {
        return amenities.applyPricing(night, getBaseNightlyRate());
    }

    private int nightAmenitiesTakeEffectFrom(int currentNight) {
        return isBooked() ? firstNight : currentNight + 1;
    }

    public List<Amenity> getAmenities() {
        return amenities.getAmenities();
    }

    public Meal applyAmenities(int night, Meal initialMeal) {
        return amenities.applyAmenities(night, initialMeal);
    }

    public void moveTo(RoomNumber newRoom) {
        roomNumber = newRoom;
    }
}
