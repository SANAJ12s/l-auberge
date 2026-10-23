package ca.ulaval.glo4002.inn.infrastructure.sqlite;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;

import ca.ulaval.glo4002.inn.infrastructure.sqlite.pantry.SQLitePantryPersistence;
import ca.ulaval.glo4002.inn.infrastructure.sqlite.rooms.SQLiteRoomsPersistence;
import ca.ulaval.glo4002.inn.infrastructure.sqlite.rooms.rejections.SQLiteRejectedRoomsPersistence;
import ca.ulaval.glo4002.inn.infrastructure.sqlite.travellers.SQLiteTravellersPersistence;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

import ca.ulaval.glo4002.inn.domain.Inn;
import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.pantry.Subscription;
import ca.ulaval.glo4002.inn.domain.pantry.SubscriptionStatus;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SQLiteInnRepositoryTest {

    private static final int INITIAL_CURRENT_NIGHT = 0;
    private static final int NEXT_CURRENT_NIGHT = 1;
    private static final String DATABASE_FILE_NAME = "inn.db";

    @Mock
    private SQLiteConnectionFactory connectionFactory;
    @Mock
    private Inn inn;
    @Mock
    private SQLitePantryPersistence pantrySQL;
    @Mock
    private SQLiteRoomsPersistence roomsSQL;
    @Mock
    private SQLiteRejectedRoomsPersistence rejectedRoomsSQL;
    @Mock
    private SQLiteTravellersPersistence travellersSQL;
    @Mock
    private Connection connection;
    @Mock
    private PreparedStatement statement;

    @InjectMocks
    private SQLiteInnRepository innSQL;

    @TempDir
    private Path temporaryDirectory;

    @Test
    void givenNonexistentDatabase_whenRepositoryIsCreated_thenDatabaseFileIsCreated() {
        Path databasePath = databasePath();

        assertFalse(Files.exists(databasePath));

        new SQLiteInnRepository(databasePath);

        assertTrue(Files.exists(databasePath));
    }

    @Test
    void givenEmptyDatabase_whenGetInn_thenInitialCurrentNightIsZero() {
        SQLiteInnRepository repository = new SQLiteInnRepository(databasePath());

        Inn inn = repository.getInn();

        assertEquals(INITIAL_CURRENT_NIGHT, inn.getCurrentNight());
    }

    @Test
    void givenSavedCurrentNight_whenNewRepositoryIsCreated_thenCurrentNightIsStillPresent() {
        Path databasePath = databasePath();
        SQLiteInnRepository repository = new SQLiteInnRepository(databasePath);
        Inn inn = repository.getInn();
        inn.executeNight();

        repository.save(inn);

        SQLiteInnRepository newRepository = new SQLiteInnRepository(databasePath);

        assertEquals(NEXT_CURRENT_NIGHT, newRepository.getInn().getCurrentNight());
    }

    @Test
    void whenSaveInn_thenSavesPantry() {
        givenSuccessfulConnection();

        innSQL.save(inn);

        verify(pantrySQL).save(inn.getPantry());
    }

    @Test
    void whenSaveInn_thenSavesRooms() {
        givenSuccessfulConnection();

        innSQL.save(inn);

        verify(roomsSQL).save(inn.getRooms());
    }

    @Test
    void whenSaveInn_thenSavesRejectedRooms() {
        givenSuccessfulConnection();

        innSQL.save(inn);

        verify(rejectedRoomsSQL).save(inn.getRejectedRooms());
    }

    @Test
    void whenSaveInn_thenSavesTravellers() {
        givenSuccessfulConnection();

        innSQL.save(inn);

        verify(travellersSQL).save(inn.getTravellers());
    }

    @Test
    void whenGetInn_thenReturnsInn() {
        SQLiteInnRepository repository = new SQLiteInnRepository(databasePath());

        Inn result = repository.getInn();

        assertEquals(INITIAL_CURRENT_NIGHT, result.getCurrentNight());
    }

    private Path databasePath() {
        return temporaryDirectory.resolve(DATABASE_FILE_NAME);
    }

    private void givenSuccessfulConnection() {
        try {
            when(connectionFactory.openConnection()).thenReturn(connection);
            when(connection.prepareStatement(anyString())).thenReturn(statement);
        } catch (SQLException exception) {
            throw new RuntimeException(exception);
        }
    }
}
