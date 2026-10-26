package ca.ulaval.glo4002.inn.infrastructure.sql.rooms.rejections;

import java.util.List;
import java.util.stream.Collectors;

import ca.ulaval.glo4002.inn.domain.rooms.RoomNumber;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.Operation;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.Reason;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.RejectedRoom;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.RejectedRooms;

public class RejectedRoomsPersistenceMapper {

    public RejectedRooms toDomain(List<RejectedRoomRow> rows) {
        return rows.stream()
                .map(RejectedRoomsPersistenceMapper::toRejectedRoom)
                .collect(Collectors.toCollection(RejectedRooms::new));
    }

    public List<RejectedRoomRow> toRows(RejectedRooms rejectedRooms) {
        return rejectedRooms.stream().map(RejectedRoomsPersistenceMapper::toRow).toList();
    }

    private static RejectedRoom toRejectedRoom(RejectedRoomRow row) {
        return new RejectedRoom(new RoomNumber(row.roomNumber()), Operation.valueOf(row.operation()),
                Reason.valueOf(row.reason()), row.rejectedNight());
    }

    private static RejectedRoomRow toRow(RejectedRoom rejectedRoom) {
        return new RejectedRoomRow(rejectedRoom.roomNumber().roomNumber(), rejectedRoom.operation().name(),
                rejectedRoom.reason().name(), rejectedRoom.rejectedNight());
    }
}
