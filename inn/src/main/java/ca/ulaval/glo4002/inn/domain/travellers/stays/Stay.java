package ca.ulaval.glo4002.inn.domain.travellers.stays;

import ca.ulaval.glo4002.inn.domain.Piece;
import ca.ulaval.glo4002.inn.domain.rooms.RoomNumber;
import ca.ulaval.glo4002.inn.domain.rooms.settings.RoomPackage;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Status;

public class Stay {

    private Status status;
    private ReservedAtNight reservedAtNight;
    private RoomPackage roomPackage;
    private StayDuration stayDuration;
    private RoomNumber roomNumber;
    private FirstNight firstNight;
    private LastNight lastNight;
    private RefusalReason refusalReason;
    private Piece totalBilledAmount;

    public Stay(Status status, ReservedAtNight reservedAtNight, RoomPackage roomPackage,
            StayDuration stayDuration, RoomNumber roomNumber, RefusalReason refusalReason) {
        this.status = status;
        this.reservedAtNight = reservedAtNight;
        this.roomPackage = roomPackage;
        this.stayDuration = stayDuration;
        this.roomNumber = roomNumber;

        this.firstNight = findFirstNight();
        this.lastNight = findLastNight();

        this.refusalReason = refusalReason;
        this.totalBilledAmount = new Piece(0);
    }

    public Stay(Status status, ReservedAtNight reservedAtNight, RoomPackage roomPackage, StayDuration stayDuration,
            RoomNumber roomNumber, FirstNight firstNight, LastNight lastNight, RefusalReason refusalReason,
            Piece totalBilledAmount) {
        this.status = status;
        this.reservedAtNight = reservedAtNight;
        this.roomPackage = roomPackage;
        this.stayDuration = stayDuration;
        this.roomNumber = roomNumber;
        this.firstNight = firstNight;
        this.lastNight = lastNight;
        this.refusalReason = refusalReason;
        this.totalBilledAmount = totalBilledAmount;
    }

    public void addNightlyFeeToBilledAmount() {
        Piece nightlyFee = roomPackage.getPiecesPerNight();

        setTotalBilledAmount(totalBilledAmount.add(nightlyFee));
    }

    public RoomNumber getRoomNumber() {
        return roomNumber;
    }

    public Piece getTotalBilledAmount() {
        return totalBilledAmount;
    }

    public RefusalReason getRefusalReason() {
        return refusalReason;
    }

    public void setRoomNumber(RoomNumber roomNumber) {
        this.roomNumber = roomNumber;
    }

    public void setTotalBilledAmount(Piece totalBilledAmount) {
        this.totalBilledAmount = totalBilledAmount;
    }

    public void setRefusalReason(RefusalReason refusalReason) {
        this.refusalReason = refusalReason;

        if (refusalReason != null) {
            this.status = Status.REFUSED;
        }
    }

    public Status getStatus() {
        return status;
    }

    public RoomPackage getRoomPackage() {
        return roomPackage;
    }

    public StayDuration getStayDuration() {
        return stayDuration;
    }

    public ReservedAtNight getReservedAtNight() {
        return reservedAtNight;
    }

    public FirstNight getFirstNight() {
        return firstNight;
    }

    public LastNight getLastNight() {
        return lastNight;
    }

    private FirstNight findFirstNight() {
        if (status == Status.REFUSED) {
            return null;
        } else {
            return new FirstNight(reservedAtNight.night() + 1);
        }
    }

    private LastNight findLastNight() {
        if (status == Status.REFUSED) {
            return null;
        } else {
            return new LastNight(firstNight.night() + stayDuration.nights() - 1);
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
        return isBooked() && firstNight.night() == night;
    }

    public boolean endsAt(int night) {
        return isActive() && lastNight.night() <= night;
    }

    public boolean hasSpentNight(int night) {
        return (isActive() || isEnded()) && firstNight.night() <= night && night <= lastNight.night();
    }

    private boolean isEnded() {
        return status == Status.ENDED;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public void endStayEarly(int night) {
        lastNight = new LastNight(night);
    }
}
