package ca.ulaval.glo4002.inn.domain;

import ca.ulaval.glo4002.inn.domain.rooms.Room;
import ca.ulaval.glo4002.inn.domain.rooms.RoomNumber;
import ca.ulaval.glo4002.inn.domain.rooms.Rooms;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.Operation;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.Reason;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.RejectedRooms;
import ca.ulaval.glo4002.inn.domain.rooms.settings.RoomPackage;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Status;
import ca.ulaval.glo4002.inn.domain.travellers.Occupant;
import ca.ulaval.glo4002.inn.domain.travellers.Traveller;
import ca.ulaval.glo4002.inn.domain.travellers.stays.RefusalReason;
import ca.ulaval.glo4002.inn.domain.travellers.stays.ReservedAtNight;
import ca.ulaval.glo4002.inn.domain.travellers.stays.Stay;
import ca.ulaval.glo4002.inn.domain.travellers.stays.StayDuration;

public class Dormitory {

    private final Rooms rooms;
    private final RejectedRooms rejectedRooms;

    public Dormitory() {
        this.rooms = new Rooms();
        this.rejectedRooms = new RejectedRooms();
    }

    public Rooms getRooms() {
        return rooms;
    }

    public RejectedRooms getRejectedRooms() {
        return rejectedRooms;
    }

    public void configureARoom(int currentNight, Room room) {
        if (!room.isValidRoom()) {
            return;
        }

        if (rooms.configIsRejectable(room)) {
            rejectedRooms.reject(
                    room,
                    currentNight,
                    Operation.SETUP,
                    Reason.ROOM_NUMBER_ALREADY_USED);
        } else {
            rooms.configure(room);
        }
    }

    public void reconfigureARoom(int currentNight, Room room) {
        if (!room.isValidRoom()) {
            return;
        }

        if (rooms.reconfigIsRejectable(room)) {
            rejectedRooms.reject(
                    room,
                    currentNight,
                    Operation.RECONFIGURE,
                    rooms.rejectionReason(room));
        } else {
            rooms.reconfigure(room);
        }
    }

    public void requestAStay(int currentNight, Traveller traveller, RoomPackage roomPackage, int stayDuration) {
        if (stayDuration < 1 || roomPackage == null) {
            return;
        }

        Room room = rooms.findSuitableRoom(traveller.getSpecies());

        RoomNumber roomNumber = null;
        RefusalReason refusalReason = null;
        Status status = Status.BOOKED;

        if (room == null) {
            refusalReason = RefusalReason.NO_COMPATIBLE_ROOM;
            status = Status.REFUSED;
        } else if (traveller.hasAlreadyBookedAStay()) {
            refusalReason = RefusalReason.ALREADY_STAYING;
            status = Status.REFUSED;
        } else {
            roomNumber = room.getRoomNumber();
            room.addOccupant(new Occupant(traveller.getExistanceNumber(), traveller.getTravellerName()));
        }

        traveller.addStay(new Stay(
                status,
                new ReservedAtNight(currentNight),
                roomPackage,
                new StayDuration(stayDuration),
                roomNumber,
                refusalReason));
    }
}
