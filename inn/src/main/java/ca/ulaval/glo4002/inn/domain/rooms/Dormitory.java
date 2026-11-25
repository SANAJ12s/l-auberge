package ca.ulaval.glo4002.inn.domain.rooms;

import ca.ulaval.glo4002.inn.domain.rooms.rejections.Operation;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.RejectedRooms;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.RoomRefusal;
import ca.ulaval.glo4002.inn.domain.rooms.settings.RoomPackage;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Status;
import ca.ulaval.glo4002.inn.domain.travellers.Occupant;
import ca.ulaval.glo4002.inn.domain.travellers.Traveller;
import ca.ulaval.glo4002.inn.domain.travellers.stays.Stay;
import ca.ulaval.glo4002.inn.domain.travellers.stays.StayRefusal;

public class Dormitory {

    private final Rooms rooms;
    private final RejectedRooms rejectedRooms;

    public Dormitory() {
        this.rooms = new Rooms();
        this.rejectedRooms = new RejectedRooms();
    }

    public Dormitory(Rooms rooms, RejectedRooms rejectedRooms) {
        this.rooms = rooms;
        this.rejectedRooms = rejectedRooms;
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
                    RoomRefusal.ROOM_NUMBER_ALREADY_USED);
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
        requestAStay(currentNight, traveller, roomPackage, stayDuration, false);
    }

    public void requestAStay(int currentNight, Traveller traveller, RoomPackage roomPackage, int stayDuration,
            boolean privateRoom) {
        Room room = privateRoom
                ? rooms.findSuitablePrivateRoom(traveller.getSpecies())
                : rooms.findSuitableRoom(traveller.getSpecies());

        RoomNumber roomNumber = null;
        StayRefusal refusalReason = null;
        Status status = Status.BOOKED;

        if (room == null) {
            refusalReason = StayRefusal.NO_COMPATIBLE_ROOM;
            status = Status.REFUSED;
        } else if (traveller.hasAlreadyBookedAStay()) {
            refusalReason = StayRefusal.ALREADY_STAYING;
            status = Status.REFUSED;
        } else {
            roomNumber = room.getRoomNumber();
            room.addOccupant(new Occupant(traveller.getExistenceNumber(), traveller.getTravellerName(), false,
                    privateRoom));
        }

        traveller.addStay(new Stay(
                status,
                currentNight,
                roomPackage,
                stayDuration,
                roomNumber,
                refusalReason,
                privateRoom));
    }
}
