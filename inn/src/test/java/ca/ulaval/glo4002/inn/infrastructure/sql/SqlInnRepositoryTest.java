package ca.ulaval.glo4002.inn.infrastructure.sql;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.Inn;
import ca.ulaval.glo4002.inn.domain.pantry.Pantry;
import ca.ulaval.glo4002.inn.domain.rooms.Rooms;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.RejectedRooms;
import ca.ulaval.glo4002.inn.domain.travellers.Travellers;
import ca.ulaval.glo4002.inn.infrastructure.sql.pantry.SqlPantryPersistence;
import ca.ulaval.glo4002.inn.infrastructure.sql.rooms.SqlRoomsPersistence;
import ca.ulaval.glo4002.inn.infrastructure.sql.rooms.rejections.SqlRejectedRoomsPersistence;
import ca.ulaval.glo4002.inn.infrastructure.sql.travellers.SqlTravellersPersistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SqlInnRepositoryTest {

    private static final int FIRST_NIGHT = 0;
    private static final int A_NIGHT = 4;
    private static final int A_LATER_NIGHT = 5;
    private static final Pantry A_PANTRY = new Pantry();
    private static final Rooms SOME_ROOMS = new Rooms();
    private static final RejectedRooms SOME_REJECTED_ROOMS = new RejectedRooms();
    private static final Travellers SOME_TRAVELLERS = new Travellers();

    @Mock
    private InnDao innDao;

    @Mock
    private SqlPantryPersistence pantryPersistence;

    @Mock
    private SqlRoomsPersistence roomsPersistence;

    @Mock
    private SqlRejectedRoomsPersistence rejectedRoomsPersistence;

    @Mock
    private SqlTravellersPersistence travellersPersistence;

    @Mock
    private Inn inn;

    @Test
    void givenNoSavedNight_whenCreated_thenGetInnReturnsAnInnAtNightZero() {
        givenNoSavedNight();

        SqlInnRepository repository = createRepository();

        assertEquals(FIRST_NIGHT, repository.getInn().getCurrentNight());
    }

    @Test
    void givenNoSavedNight_whenCreated_thenSavesTheNewInnNight() {
        givenNoSavedNight();

        createRepository();

        verify(innDao).saveCurrentNight(FIRST_NIGHT);
    }

    @Test
    void givenSavedNight_whenCreated_thenGetInnReturnsAnInnAtThatNight() {
        givenSavedNight();

        SqlInnRepository repository = createRepository();

        assertEquals(A_NIGHT, repository.getInn().getCurrentNight());
    }

    @Test
    void givenSavedNight_whenCreated_thenInnIsAssembledFromTheLoadedPieces() {
        givenSavedNight();

        Inn loadedInn = createRepository().getInn();

        assertSame(A_PANTRY, loadedInn.getPantry());
        assertSame(SOME_ROOMS, loadedInn.getRooms());
        assertSame(SOME_REJECTED_ROOMS, loadedInn.getRejectedRooms());
        assertSame(SOME_TRAVELLERS, loadedInn.getTravellers());
    }

    @Test
    void givenSavedNight_whenSave_thenSavesEachPieceThenTheCurrentNight() {
        givenSavedNight();
        SqlInnRepository repository = createRepository();
        when(inn.getPantry()).thenReturn(A_PANTRY);
        when(inn.getRooms()).thenReturn(SOME_ROOMS);
        when(inn.getRejectedRooms()).thenReturn(SOME_REJECTED_ROOMS);
        when(inn.getTravellers()).thenReturn(SOME_TRAVELLERS);
        when(inn.getCurrentNight()).thenReturn(A_LATER_NIGHT);

        repository.save(inn);

        InOrder inOrder = inOrder(innDao, pantryPersistence, roomsPersistence, rejectedRoomsPersistence,
                travellersPersistence);
        inOrder.verify(pantryPersistence).save(A_PANTRY);
        inOrder.verify(roomsPersistence).save(SOME_ROOMS);
        inOrder.verify(rejectedRoomsPersistence).save(SOME_REJECTED_ROOMS);
        inOrder.verify(travellersPersistence).save(SOME_TRAVELLERS);
        inOrder.verify(innDao).saveCurrentNight(A_LATER_NIGHT);
    }

    @Test
    void givenSavedNight_whenSave_thenGetInnReturnsTheSavedInn() {
        givenSavedNight();
        SqlInnRepository repository = createRepository();

        repository.save(inn);

        assertSame(inn, repository.getInn());
    }

    private void givenNoSavedNight() {
        when(innDao.findCurrentNight()).thenReturn(Optional.empty());
    }

    private void givenSavedNight() {
        when(innDao.findCurrentNight()).thenReturn(Optional.of(A_NIGHT));
        when(pantryPersistence.load()).thenReturn(A_PANTRY);
        when(roomsPersistence.load()).thenReturn(SOME_ROOMS);
        when(rejectedRoomsPersistence.load()).thenReturn(SOME_REJECTED_ROOMS);
        when(travellersPersistence.load()).thenReturn(SOME_TRAVELLERS);
    }

    private SqlInnRepository createRepository() {
        return new SqlInnRepository(innDao, pantryPersistence, roomsPersistence, rejectedRoomsPersistence,
                travellersPersistence);
    }
}
