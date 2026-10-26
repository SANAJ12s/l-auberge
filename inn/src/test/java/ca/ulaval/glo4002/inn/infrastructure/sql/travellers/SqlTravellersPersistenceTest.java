package ca.ulaval.glo4002.inn.infrastructure.sql.travellers;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.travellers.Travellers;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SqlTravellersPersistenceTest {

    private static final String AN_EXISTANCE_NUMBER = "EX-1";
    private static final List<TravellerRow> SOME_TRAVELLER_ROWS = List.of(
            new TravellerRow(AN_EXISTANCE_NUMBER, "Alice", "QUIDAM", 70, "SALARIA"));
    private static final List<StayRow> SOME_STAY_ROWS = List.of(
            new StayRow(AN_EXISTANCE_NUMBER, "ACTIVE", 1, "ROYAL", 3, 7, 2, 4, null, 450f));

    @Mock
    private TravellerDao travellerDao;

    @Mock
    private StayDao stayDao;

    @Mock
    private TravellersPersistenceMapper mapper;

    @InjectMocks
    private SqlTravellersPersistence persistence;

    private Travellers travellers;

    @BeforeEach
    void setUp() {
        travellers = new Travellers();
    }

    @Test
    void whenLoad_thenReturnsTravellersMappedFromAllTravellerAndStayRows() {
        when(travellerDao.findAll()).thenReturn(SOME_TRAVELLER_ROWS);
        when(stayDao.findAll()).thenReturn(SOME_STAY_ROWS);
        when(mapper.toDomain(SOME_TRAVELLER_ROWS, SOME_STAY_ROWS)).thenReturn(travellers);

        Travellers loadedTravellers = persistence.load();

        assertSame(travellers, loadedTravellers);
    }

    @Test
    void whenSave_thenDeletesStaysThenTravellersThenInsertsTravellersThenStays() {
        when(mapper.toTravellerRows(travellers)).thenReturn(SOME_TRAVELLER_ROWS);
        when(mapper.toStayRows(travellers)).thenReturn(SOME_STAY_ROWS);

        persistence.save(travellers);

        InOrder inOrder = inOrder(travellerDao, stayDao);
        inOrder.verify(stayDao).deleteAll();
        inOrder.verify(travellerDao).deleteAll();
        inOrder.verify(travellerDao).insertAll(SOME_TRAVELLER_ROWS);
        inOrder.verify(stayDao).insertAll(SOME_STAY_ROWS);
    }
}
