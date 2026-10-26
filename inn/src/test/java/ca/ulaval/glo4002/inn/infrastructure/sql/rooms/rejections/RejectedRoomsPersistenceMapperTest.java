package ca.ulaval.glo4002.inn.infrastructure.sql.rooms.rejections;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.inn.domain.rooms.RoomNumber;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.Operation;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.Reason;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.RejectedRoom;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.RejectedRooms;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RejectedRoomsPersistenceMapperTest {

    private static final RejectedRoom A_REJECTED_ROOM = new RejectedRoom(new RoomNumber(7), Operation.SETUP,
            Reason.ROOM_NUMBER_ALREADY_USED, 3);
    private static final RejectedRoomRow A_ROW = new RejectedRoomRow(7, "SETUP", "ROOM_NUMBER_ALREADY_USED", 3);
    private static final RejectedRoom ANOTHER_REJECTED_ROOM = new RejectedRoom(new RoomNumber(12),
            Operation.RECONFIGURE, Reason.ROOM_NOT_EMPTY, 5);
    private static final RejectedRoomRow ANOTHER_ROW = new RejectedRoomRow(12, "RECONFIGURE", "ROOM_NOT_EMPTY", 5);

    private RejectedRoomsPersistenceMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new RejectedRoomsPersistenceMapper();
    }

    @Test
    void givenRows_whenToDomain_thenReturnsOneRejectedRoomPerRowInOrder() {
        RejectedRooms rejectedRooms = mapper.toDomain(List.of(A_ROW, ANOTHER_ROW));

        assertEquals(List.of(A_REJECTED_ROOM, ANOTHER_REJECTED_ROOM), rejectedRooms);
    }

    @Test
    void givenRejectedRooms_whenToRows_thenReturnsOneRowPerRejectedRoomInOrder() {
        RejectedRooms rejectedRooms = new RejectedRooms();
        rejectedRooms.add(A_REJECTED_ROOM);
        rejectedRooms.add(ANOTHER_REJECTED_ROOM);

        List<RejectedRoomRow> rows = mapper.toRows(rejectedRooms);

        assertEquals(List.of(A_ROW, ANOTHER_ROW), rows);
    }
}
