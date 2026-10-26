package ca.ulaval.glo4002.inn.infrastructure.sql.rooms;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.rooms.Rooms;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SqlRoomsPersistenceTest {

    private static final List<RoomRow> SOME_ROOM_ROWS = List.of(new RoomRow(12, "STANDARD", "NORMAL", "TEMPERATE", 2));
    private static final List<OccupantRow> SOME_OCCUPANT_ROWS = List.of(new OccupantRow(12, "EX-123", "Alice"));

    @Mock
    private RoomDao roomDao;

    @Mock
    private OccupantDao occupantDao;

    @Mock
    private RoomsPersistenceMapper mapper;

    @InjectMocks
    private SqlRoomsPersistence persistence;

    private Rooms rooms;

    @BeforeEach
    void setUp() {
        rooms = new Rooms();
    }

    @Test
    void whenLoad_thenReturnsRoomsMappedFromAllRoomAndOccupantRows() {
        when(roomDao.findAll()).thenReturn(SOME_ROOM_ROWS);
        when(occupantDao.findAll()).thenReturn(SOME_OCCUPANT_ROWS);
        when(mapper.toDomain(SOME_ROOM_ROWS, SOME_OCCUPANT_ROWS)).thenReturn(rooms);

        Rooms loadedRooms = persistence.load();

        assertSame(rooms, loadedRooms);
    }

    @Test
    void whenSave_thenDeletesOccupantsThenRoomsThenInsertsRoomsThenOccupants() {
        when(mapper.toRoomRows(rooms)).thenReturn(SOME_ROOM_ROWS);
        when(mapper.toOccupantRows(rooms)).thenReturn(SOME_OCCUPANT_ROWS);

        persistence.save(rooms);

        InOrder inOrder = inOrder(roomDao, occupantDao);
        inOrder.verify(occupantDao).deleteAll();
        inOrder.verify(roomDao).deleteAll();
        inOrder.verify(roomDao).insertAll(SOME_ROOM_ROWS);
        inOrder.verify(occupantDao).insertAll(SOME_OCCUPANT_ROWS);
    }
}
