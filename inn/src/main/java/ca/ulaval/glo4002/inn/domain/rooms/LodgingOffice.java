package ca.ulaval.glo4002.inn.domain.rooms;

import ca.ulaval.glo4002.inn.domain.rooms.rejections.Operation;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.RejectedRooms;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.RoomRefusal;
import ca.ulaval.glo4002.inn.domain.travellers.Occupant;
import ca.ulaval.glo4002.inn.domain.travellers.Traveller;
import ca.ulaval.glo4002.inn.domain.travellers.stays.Reservation;
import ca.ulaval.glo4002.inn.domain.travellers.stays.RoomPackage;
import ca.ulaval.glo4002.inn.domain.travellers.stays.Stay;
import ca.ulaval.glo4002.inn.domain.travellers.stays.StayRefusal;

public class LodgingOffice {

    private final Dormitory dormitory;
    private final RejectedRooms rejectedRooms;

    public LodgingOffice() {
        this.dormitory = new Dormitory();
        this.rejectedRooms = new RejectedRooms();
    }

    public LodgingOffice(Dormitory dormitory, RejectedRooms rejectedRooms) {
        this.dormitory = dormitory;
        this.rejectedRooms = rejectedRooms;
    }

    public LodgingOffice copy() {
        return new LodgingOffice(dormitory.copy(), rejectedRooms.copy());
    }

    public Dormitory getDormitory() {
        return dormitory;
    }

    public RejectedRooms getRejectedRooms() {
        return rejectedRooms;
    }

    public void configureARoom(int currentNight, Room room) {
        if (!room.isValidRoom()) {
            return;
        }

        if (dormitory.exists(room)) {
            rejectedRooms.reject(
                    room,
                    currentNight,
                    Operation.SETUP,
                    RoomRefusal.ROOM_NUMBER_ALREADY_USED);
        } else {
            dormitory.configure(room);
        }
    }

    public void reconfigureARoom(int currentNight, Room room) {
        if (!room.isValidRoom()) {
            return;
        }

        RoomRefusal refusal = dormitory.rejectionReason(room);
        if (refusal != null) {
            rejectedRooms.reject(
                    room,
                    currentNight,
                    Operation.RECONFIGURE,
                    refusal);
        } else {
            dormitory.reconfigure(room);
        }
    }

    public void requestAStay(int currentNight, Traveller traveller, RoomPackage roomPackage, int stayDuration) {
        requestAStay(currentNight, traveller, roomPackage, stayDuration, false);
    }

    public void requestAStay(int currentNight, Traveller traveller, RoomPackage roomPackage, int stayDuration,
            boolean privateRoom) {
        Room room = privateRoom
                ? dormitory.findSuitablePrivateRoom(traveller.getSpecies())
                : dormitory.findSuitableRoom(traveller.getSpecies());

        Reservation reservation = new Reservation(currentNight, roomPackage, stayDuration, privateRoom);

        if (room == null) {
            traveller.addStay(Stay.refused(reservation, StayRefusal.NO_COMPATIBLE_ROOM));
        } else if (traveller.hasAlreadyBookedAStay()) {
            traveller.addStay(Stay.refused(reservation, StayRefusal.ALREADY_STAYING));
        } else {
            room.addOccupant(new Occupant(traveller.getExistenceNumber(), traveller.getTravellerName(), false,
                    privateRoom));
            traveller.addStay(Stay.booked(reservation, room.getRoomNumber()));
        }
    }
}
