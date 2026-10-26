package ca.ulaval.glo4002.inn.infrastructure.sqlite;

import java.nio.file.Path;

import ca.ulaval.glo4002.inn.domain.InnRepository;
import ca.ulaval.glo4002.inn.infrastructure.sql.InnDao;
import ca.ulaval.glo4002.inn.infrastructure.sql.SqlInnRepository;
import ca.ulaval.glo4002.inn.infrastructure.sql.SqlStatementExecutor;
import ca.ulaval.glo4002.inn.infrastructure.sql.pantry.FoodReserveDao;
import ca.ulaval.glo4002.inn.infrastructure.sql.pantry.PantryPersistenceMapper;
import ca.ulaval.glo4002.inn.infrastructure.sql.pantry.ProcessedOrderDao;
import ca.ulaval.glo4002.inn.infrastructure.sql.pantry.ShipmentDao;
import ca.ulaval.glo4002.inn.infrastructure.sql.pantry.SqlPantryPersistence;
import ca.ulaval.glo4002.inn.infrastructure.sql.pantry.SubscriptionDao;
import ca.ulaval.glo4002.inn.infrastructure.sql.rooms.OccupantDao;
import ca.ulaval.glo4002.inn.infrastructure.sql.rooms.RoomDao;
import ca.ulaval.glo4002.inn.infrastructure.sql.rooms.RoomsPersistenceMapper;
import ca.ulaval.glo4002.inn.infrastructure.sql.rooms.SqlRoomsPersistence;
import ca.ulaval.glo4002.inn.infrastructure.sql.rooms.rejections.RejectedRoomDao;
import ca.ulaval.glo4002.inn.infrastructure.sql.rooms.rejections.RejectedRoomsPersistenceMapper;
import ca.ulaval.glo4002.inn.infrastructure.sql.rooms.rejections.SqlRejectedRoomsPersistence;
import ca.ulaval.glo4002.inn.infrastructure.sql.travellers.SqlTravellersPersistence;
import ca.ulaval.glo4002.inn.infrastructure.sql.travellers.StayDao;
import ca.ulaval.glo4002.inn.infrastructure.sql.travellers.TravellerDao;
import ca.ulaval.glo4002.inn.infrastructure.sql.travellers.TravellersPersistenceMapper;

public final class SQLiteInnRepositoryFactory {

    private SQLiteInnRepositoryFactory() {
    }

    public static InnRepository create(Path databasePath) {
        SqlStatementExecutor executor = new SqlStatementExecutor(SQLiteDataSourceFactory.create(databasePath));
        new SQLiteSchemaInitializer(executor).initialize();
        return new SqlInnRepository(new InnDao(executor), createPantryPersistence(executor),
                createRoomsPersistence(executor), createRejectedRoomsPersistence(executor),
                createTravellersPersistence(executor));
    }

    private static SqlPantryPersistence createPantryPersistence(SqlStatementExecutor executor) {
        return new SqlPantryPersistence(new FoodReserveDao(executor), new ShipmentDao(executor),
                new ProcessedOrderDao(executor), new SubscriptionDao(executor), new PantryPersistenceMapper());
    }

    private static SqlRoomsPersistence createRoomsPersistence(SqlStatementExecutor executor) {
        return new SqlRoomsPersistence(new RoomDao(executor), new OccupantDao(executor), new RoomsPersistenceMapper());
    }

    private static SqlRejectedRoomsPersistence createRejectedRoomsPersistence(SqlStatementExecutor executor) {
        return new SqlRejectedRoomsPersistence(new RejectedRoomDao(executor), new RejectedRoomsPersistenceMapper());
    }

    private static SqlTravellersPersistence createTravellersPersistence(SqlStatementExecutor executor) {
        return new SqlTravellersPersistence(new TravellerDao(executor), new StayDao(executor),
                new TravellersPersistenceMapper());
    }
}
