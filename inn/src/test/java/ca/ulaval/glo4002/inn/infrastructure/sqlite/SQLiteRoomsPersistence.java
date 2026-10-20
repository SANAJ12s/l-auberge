package ca.ulaval.glo4002.inn.infrastructure.sqlite.rooms;

import ca.ulaval.glo4002.inn.domain.rooms.Rooms;
import ca.ulaval.glo4002.inn.infrastructure.sqlite.SQLiteConnectionFactory;

public class SQLiteRoomsPersistence {

    private final SQLiteConnectionFactory connectionFactory;

    public SQLiteRoomsPersistence(SQLiteConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
    }

    public Rooms load() {
        // TODO: Load rooms
        return new Rooms();
    }

    public void save(Rooms rooms) {
        // TODO: Save rooms
    }
}
