package ca.ulaval.glo4002.inn.domain.rooms;

import ca.ulaval.glo4002.inn.domain.ActionContext;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.Reason;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Ambiance;
import ca.ulaval.glo4002.inn.domain.travellers.Occupant;

import java.util.Arrays;
import java.util.List;

public class Room {

    private RoomNumber roomNumber;
    private Ambiance ambiance;
    private RoomCapacity roomCapacity;

    public Room(RoomNumber roomNumber, Ambiance ambiance, RoomCapacity roomCapacity) {
        this.roomNumber = roomNumber;
        this.ambiance = ambiance;
        this.roomCapacity = roomCapacity;
    }

    public RoomNumber getRoomNumber() {
        return roomNumber;
    }

    public Ambiance getAmbiance() {
        return ambiance;
    }

    public RoomCapacity getRoomCapacity() {
        return roomCapacity;
    }

    public boolean isValidRoom() {
        return roomNumber.isValid() && ambiance.isValid() && roomCapacity.isValid();
    }

    public RoomFreeSpaces getRoomFreeSpaces() {
        return new RoomFreeSpaces(1); //TODO implementer free spaces -> max - occupants
    }

    public List<Occupant> getOccupants() {
        List<Occupant> emptyList = List.of();
        return emptyList; //TODO TRAVELLERS AND STAYS
    }

    public boolean reconfigIsRejectable(ActionContext context) {
        return !context.rooms().exists(this);//TODO VERIFY ROOM EMPTY
    }

    public boolean configIsRejectable(ActionContext context) {
        return context.rooms().exists(this);//TODO VERIFY ROOM EMPTY
    }

    public Reason rejectionReason(ActionContext context) {
        if (!context.rooms().exists(this)){
            return Reason.ROOM_NOT_FOUND;
        }
        //TODO REASON WHEN ROOM EMPTY
        return null;
    }

}
