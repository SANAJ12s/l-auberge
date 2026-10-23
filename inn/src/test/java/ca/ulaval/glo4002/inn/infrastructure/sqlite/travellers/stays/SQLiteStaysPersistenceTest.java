package ca.ulaval.glo4002.inn.infrastructure.sqlite.travellers.stays;

import ca.ulaval.glo4002.inn.domain.Piece;
import ca.ulaval.glo4002.inn.domain.rooms.RoomNumber;
import ca.ulaval.glo4002.inn.domain.rooms.settings.RoomPackage;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Status;
import ca.ulaval.glo4002.inn.domain.travellers.stays.*;
import ca.ulaval.glo4002.inn.infrastructure.sqlite.SQLiteConnectionFactory;
import ca.ulaval.glo4002.inn.infrastructure.sqlite.SQLiteDatabaseInitializer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SQLiteStaysPersistenceTest {

    private static final String A_TRAVELLER_EXISTANCE_NUMBER = "6767";
    private static final ReservedAtNight A_RESERVED_AT_NIGHT = new ReservedAtNight(1);
    private static final RoomPackage A_ROOM_PACKAGE = RoomPackage.values()[0];
    private static final StayDuration A_STAY_DURATION = new StayDuration(2);
    private static final RoomNumber A_ROOM_NUMBER = new RoomNumber(1);
    private static final Piece A_TOTAL_BILLED_AMOUNT = new Piece(100);

    private static final Stay A_STAY = new Stay(
            Status.values()[0],
            A_RESERVED_AT_NIGHT,
            A_ROOM_PACKAGE,
            A_STAY_DURATION,
            A_ROOM_NUMBER,
            null
    );

    private SQLiteStaysPersistence staysPersistence;

    @TempDir
    Path temporaryDirectory;

    @BeforeEach
    void setUp() {
        staysPersistence = createPersistence();
    }

    private Path databasePath() {
        return temporaryDirectory.resolve("inn.db");
    }

    private SQLiteStaysPersistence createPersistence() {
        SQLiteConnectionFactory connectionFactory = new SQLiteConnectionFactory(databasePath());

        new SQLiteDatabaseInitializer(connectionFactory).initialize();

        return new SQLiteStaysPersistence(connectionFactory);
    }

    @Test
    void givenEmptyDatabase_whenLoad_thenReturnsEmptyStays() {
        Stays stays = staysPersistence.load(A_TRAVELLER_EXISTANCE_NUMBER);

        assertTrue(stays.isEmpty());
    }

    @Test
    void givenSavedStay_whenLoad_thenStayIsPresent() {
        A_STAY.setTotalBilledAmount(A_TOTAL_BILLED_AMOUNT);

        Stays stays = new Stays();
        stays.addStay(A_STAY);

        staysPersistence.save(stays, A_TRAVELLER_EXISTANCE_NUMBER);

        Stays loadedStays = staysPersistence.load(A_TRAVELLER_EXISTANCE_NUMBER);

        assertEquals(1, loadedStays.size());

        Stay loadedStay = loadedStays.iterator().next();

        assertEquals(A_STAY.getStatus(), loadedStay.getStatus());
        assertEquals(A_RESERVED_AT_NIGHT, loadedStay.getReservedAtNight());
        assertEquals(A_ROOM_PACKAGE, loadedStay.getRoomPackage());
        assertEquals(A_STAY_DURATION, loadedStay.getStayDuration());
        assertEquals(A_ROOM_NUMBER, loadedStay.getRoomNumber());
        assertEquals(A_TOTAL_BILLED_AMOUNT.getAmount(), loadedStay.getTotalBilledAmount().getAmount());
    }
}