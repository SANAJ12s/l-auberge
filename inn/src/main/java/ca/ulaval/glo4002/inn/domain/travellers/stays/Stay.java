package ca.ulaval.glo4002.inn.domain.travellers.stays;

import ca.ulaval.glo4002.inn.domain.Piece;
import ca.ulaval.glo4002.inn.domain.rooms.Room;
import ca.ulaval.glo4002.inn.domain.rooms.RoomNumber;
import ca.ulaval.glo4002.inn.domain.rooms.settings.RoomPackage;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Status;

public class Stay {

    private Status status;
    private Reservation reservation;
    private StayDuration stayDuration;
    private RoomPackage roomPackage;
    private RoomNumber roomNumber;
    private RefusalReason refusalReason;
    private TotalBilledAmount totalBilledAmount;

    public Stay(RoomPackage roomPackage, StayDuration stayDuration) {
        this.roomPackage = roomPackage;
        this.stayDuration = stayDuration;
    }

    public void reserveRoom(Room room, int reservedAtNight) {
        setRoomNumber(room.getRoomNumber());

        Reservation reservation = new Reservation(reservedAtNight, stayDuration);
        setReservation(reservation);

        setTotalBilledAmount(new TotalBilledAmount(new Piece(0)));
        setRefusalReason(null);
    }

    public void addNightlyFeeToBilledAmount() {
        Piece nightlyFee = roomPackage.getPiecesPerNight();

        setTotalBilledAmount(
                new TotalBilledAmount(
                        totalBilledAmount.totalBilledAmount().add(nightlyFee)));
    }

    public RoomNumber getRoomNumber() {
        return roomNumber;
    }

    public Reservation getReservation() {
        return reservation;
    }

    public TotalBilledAmount getTotalBilledAmount() {
        return totalBilledAmount;
    }

    public RefusalReason getRefusalReason() {
        return refusalReason;
    }

    public void setRoomNumber(RoomNumber roomNumber) {
        this.roomNumber = roomNumber;
    }

    public void setReservation(Reservation reservation) {
        this.reservation = reservation;
    }

    public void setTotalBilledAmount(TotalBilledAmount totalBilledAmount) {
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
}


