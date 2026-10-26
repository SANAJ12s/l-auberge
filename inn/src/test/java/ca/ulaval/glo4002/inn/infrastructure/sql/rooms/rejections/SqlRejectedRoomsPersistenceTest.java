package ca.ulaval.glo4002.inn.infrastructure.sql.rooms.rejections;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.rooms.rejections.RejectedRooms;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SqlRejectedRoomsPersistenceTest {

    private static final List<RejectedRoomRow> SOME_ROWS = List.of(new RejectedRoomRow(7, "SETUP",
            "ROOM_NUMBER_ALREADY_USED", 3));

    @Mock
    private RejectedRoomDao dao;

    @Mock
    private RejectedRoomsPersistenceMapper mapper;

    @InjectMocks
    private SqlRejectedRoomsPersistence persistence;

    private RejectedRooms rejectedRooms;

    @BeforeEach
    void setUp() {
        rejectedRooms = new RejectedRooms();
    }

    @Test
    void whenLoad_thenReturnsRejectedRoomsMappedFromAllRows() {
        when(dao.findAll()).thenReturn(SOME_ROWS);
        when(mapper.toDomain(SOME_ROWS)).thenReturn(rejectedRooms);

        RejectedRooms loadedRejectedRooms = persistence.load();

        assertSame(rejectedRooms, loadedRejectedRooms);
    }

    @Test
    void whenSave_thenDeletesAllRowsThenInsertsTheMappedRows() {
        when(mapper.toRows(rejectedRooms)).thenReturn(SOME_ROWS);

        persistence.save(rejectedRooms);

        InOrder inOrder = inOrder(dao);
        inOrder.verify(dao).deleteAll();
        inOrder.verify(dao).insertAll(SOME_ROWS);
    }
}
