package ca.ulaval.glo4002.inn.interfaces.rest.mappers;

import ca.ulaval.glo4002.inn.domain.rooms.*;
import ca.ulaval.glo4002.inn.domain.rooms.actions.RoomConfiguration;
import ca.ulaval.glo4002.inn.domain.rooms.actions.RoomReconfiguration;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Ambiance;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Atmosphere;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Gravity;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Temperature;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.RoomReconfigurationRequest;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.RoomRequest;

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
}
