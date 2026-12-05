package ca.ulaval.glo4002.inn.interfaces.rest.mappers;

import java.util.Comparator;
import java.util.List;

import ca.ulaval.glo4002.inn.domain.rooms.*;
import ca.ulaval.glo4002.inn.domain.rooms.actions.ConfigureRoomAction;
import ca.ulaval.glo4002.inn.domain.rooms.actions.ReconfigureRoomAction;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.RejectedRoom;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.RejectedRooms;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Atmosphere;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Gravity;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Requirements;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Temperature;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.request.RoomReconfigurationRequest;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.request.RoomRequest;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.rooms.RejectedRoomsResponse;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.rooms.RoomsResponse;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.travellers.OccupantResponse;

public class RoomMapper {

    public ConfigureRoomAction toAction(RoomRequest request) {
        Room room = createRoom(
                request.roomNumber(),
                request.atmosphere(),
                request.gravity(),
                request.temperature(),
                request.capacity());
        return new ConfigureRoomAction(room);
    }

    public ReconfigureRoomAction toAction(int roomNumber, RoomReconfigurationRequest request) {
        Room room = createRoom(
                roomNumber,
                request.atmosphere(),
                request.gravity(),
                request.temperature(),
                request.capacity());
        return new ReconfigureRoomAction(room);
    }

    private Room createRoom(
            int roomNumber,
            String atmosphere,
            String gravity,
            String temperature,
            int capacity) {
        Requirements requirements = new Requirements(
                Atmosphere.fromString(atmosphere),
                Gravity.fromString(gravity),
                Temperature.fromString(temperature));

        return new Room(new RoomNumber(roomNumber), requirements, capacity);
    }

    public List<RoomsResponse> toResponse(Dormitory dormitory) {
        List<Room> roomList = dormitory.getAll()
                .stream()
                .sorted(Comparator.comparing(Room -> Room.getRoomNumber().roomNumber()))
                .toList();
        return roomList.stream()
                .map(this::toResponse)
                .toList();
    }

    private RoomsResponse toResponse(Room room) {
        List<OccupantResponse> occupants = room.getOccupants()
                .stream()
                .sorted(Comparator.comparing(occupant -> occupant.existenceNumber().value()))
                .map(occupant -> new OccupantResponse(
                        occupant.existenceNumber().value(),
                        occupant.travellerName()))
                .toList();

        return new RoomsResponse(
                room.getRoomNumber().roomNumber(),
                room.getCleanedLastNight(),
                room.getAmbiance().atmosphere().toString(),
                room.getAmbiance().gravity().toString(),
                room.getAmbiance().temperature().toString(),
                room.getRoomCapacity(),
                room.getRoomFreeSpaces(),
                occupants);
    }

    public List<RejectedRoomsResponse> toResponse(RejectedRooms rejectedRooms) {
        return rejectedRooms.getAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private RejectedRoomsResponse toResponse(RejectedRoom rejectedRoom) {
        return new RejectedRoomsResponse(
                rejectedRoom.roomNumber().roomNumber(),
                rejectedRoom.operation().toString(),
                rejectedRoom.rejectedNight(),
                rejectedRoom.reason().toString());
    }
}
