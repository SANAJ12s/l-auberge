package ca.ulaval.glo4002.inn.domain.travellers.stays;

import java.math.BigDecimal;

import ca.ulaval.glo4002.inn.domain.Piece;
import ca.ulaval.glo4002.inn.domain.rooms.RoomNumber;
import ca.ulaval.glo4002.inn.domain.rooms.settings.RoomPackage;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Status;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.Amenities;

public class Stay {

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
    private StayFoodInfo stayFoodInfo;
    private Amenities amenities;

    public Stay(Status status, int reservedAtNight, RoomPackage roomPackage,
                int stayDuration, RoomNumber roomNumber, StayRefusal refusalReason) {
        this.status = status;
        this.reservedAtNight = reservedAtNight;
        this.roomPackage = roomPackage;
        this.stayDuration = stayDuration;
        this.roomNumber = roomNumber;

        this.firstNight = findFirstNight();
        this.lastNight = findLastNight();

        this.refusalReason = refusalReason;
        this.totalBilledAmount = new Piece(BigDecimal.ZERO);
    }

    public Stay(Status status, int reservedAtNight, RoomPackage roomPackage, int stayDuration, RoomNumber roomNumber,
                Integer firstNight, Integer lastNight, StayRefusal refusalReason, Piece totalBilledAmount,
                Boolean lastMealSatisfied /* , StayFoodInfo stayFoodInfo */) {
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
        // this.stayFoodInfo = stayFoodInfo;
    }

    public void addNightlyFeeToBilledAmount() {
        Piece nightlyFee = roomPackage.getPiecesPerNight();
        Piece totalAmount = amenities.applyPricing(nightlyFee);
        totalBilledAmount = totalBilledAmount.add(totalAmount);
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

    public StayFoodInfo applyAmenities(StayFoodInfo initialStayFoodInfo) {
        return amenities.applyAmenities(initialStayFoodInfo);
    }
}
