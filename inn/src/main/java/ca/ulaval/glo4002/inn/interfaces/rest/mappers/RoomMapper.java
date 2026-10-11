package ca.ulaval.glo4002.inn.interfaces.rest.mappers;

import java.util.Comparator;
import java.util.List;

import ca.ulaval.glo4002.inn.domain.rooms.*;
import ca.ulaval.glo4002.inn.domain.rooms.actions.RoomConfiguration;
import ca.ulaval.glo4002.inn.domain.rooms.actions.RoomReconfiguration;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.RejectedRoom;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.RejectedRooms;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Ambiance;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Atmosphere;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Gravity;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Temperature;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.request.RoomReconfigurationRequest;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.request.RoomRequest;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.travellers.OccupantResponse;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.rooms.RejectedRoomsResponse;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.rooms.RoomsResponse;

public class RoomMapper {

    public RoomConfiguration toDomain(RoomRequest request) {
        Room room = createRoom(
                request.roomNumber,
                request.atmosphere,
                request.gravity,
                request.temperature,
                request.capacity);
        return new RoomConfiguration(room);
    }

    public RoomReconfiguration toDomain(int roomNumber, RoomReconfigurationRequest request) {
        Room room = createRoom(
                roomNumber,
                request.atmosphere,
                request.gravity,
                request.temperature,
                request.capacity);
        return new RoomReconfiguration(room);
    }

    private Room createRoom(
            int roomNumber,
            String atmosphere,
            String gravity,
            String temperature,
            int capacity) {
        Ambiance ambiance = new Ambiance(
                Atmosphere.fromString(atmosphere),
                Gravity.fromString(gravity),
                Temperature.fromString(temperature));

        return new Room(new RoomNumber(roomNumber), ambiance, new RoomCapacity(capacity));
    }

    public List<RoomsResponse> toResponse(Rooms rooms) {
        List<Room> roomList = rooms.values()
                .stream()
                .sorted(Comparator.comparing(Room -> Room.getRoomNumber().roomNumber()))
                .toList();
        return roomList.stream()
                .map(this::toResponse)
                .toList();
    }
   /* Le numéro d’existence
    C’est une chaîne opaque. Le système n’y suppose aucun format. EX-01, EX-4417-Q et ZZ sont trois numéros parfaitement valides.

            « Numéro d’existence croissant » veut donc dire ordre ordinal sur la chaîne, caractère par caractère, par point de code Unicode. C’est String.compareTo en Java, < en JavaScript.

    Ce n’est pas un tri numérique. Donc EX-100 < EX-99.

    Le nom
    Se compare caractère par caractère, par point de code Unicode. C’est String.compareTo en Java, < en JavaScript.*/


    private RoomsResponse toResponse(Room room) {
        List<OccupantResponse> occupants = room.getOccupants()
                .stream()
                .sorted(Comparator.comparing(occupant -> occupant.existanceNumber().existanceNumber()))
                .map(occupant -> new OccupantResponse(
                        occupant.existanceNumber().existanceNumber(),
                        occupant.travellerName().travellerName()))
                .toList();

        return new RoomsResponse(
                room.getRoomNumber().roomNumber(),
                room.getAmbiance().atmosphere().toString(),
                room.getAmbiance().gravity().toString(),
                room.getAmbiance().temperature().toString(),
                room.getRoomCapacity().capacity(),
                room.getRoomFreeSpaces().roomFreeSpaces(),
                occupants);
    }

    public List<RejectedRoomsResponse> toResponse(RejectedRooms rejectedRooms) {
        return rejectedRooms.stream()
                .map(this::toResponse)
                .toList();
    }

    private RejectedRoomsResponse toResponse(RejectedRoom rejectedRoom) {
        return new RejectedRoomsResponse(
                rejectedRoom.roomNumber().roomNumber(),
                rejectedRoom.operation().toString(),
                rejectedRoom.rejectedNight(),
                rejectedRoom.reason().toString()

        );
    }
}
