package ca.ulaval.glo4002.inn.infrastructure.sql;

import ca.ulaval.glo4002.inn.domain.Inn;
import ca.ulaval.glo4002.inn.domain.InnRepository;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.Departures;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.LastNightSummarySnapshotter;
import ca.ulaval.glo4002.inn.domain.pantry.Pantry;
import ca.ulaval.glo4002.inn.domain.rooms.Rooms;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.RejectedRooms;
import ca.ulaval.glo4002.inn.domain.travellers.Travellers;
import ca.ulaval.glo4002.inn.infrastructure.sql.pantry.SqlPantryPersistence;
import ca.ulaval.glo4002.inn.infrastructure.sql.rooms.SqlRoomsPersistence;
import ca.ulaval.glo4002.inn.infrastructure.sql.rooms.rejections.SqlRejectedRoomsPersistence;
import ca.ulaval.glo4002.inn.infrastructure.sql.travellers.SqlTravellersPersistence;

public class SqlInnRepository implements InnRepository {

    private final InnDao innDao;
    private final SqlPantryPersistence pantryPersistence;
    private final SqlRoomsPersistence roomsPersistence;
    private final SqlRejectedRoomsPersistence rejectedRoomsPersistence;
    private final SqlTravellersPersistence travellersPersistence;

    private Inn inn;

    public SqlInnRepository(InnDao innDao, SqlPantryPersistence pantryPersistence, SqlRoomsPersistence roomsPersistence,
            SqlRejectedRoomsPersistence rejectedRoomsPersistence, SqlTravellersPersistence travellersPersistence) {
        this.innDao = innDao;
        this.pantryPersistence = pantryPersistence;
        this.roomsPersistence = roomsPersistence;
        this.rejectedRoomsPersistence = rejectedRoomsPersistence;
        this.travellersPersistence = travellersPersistence;
        this.inn = innDao.findCurrentNight().map(this::loadInn).orElseGet(this::createInn);
    }

    @Override
    public Inn getInn() {
        return inn;
    }

    @Override
    public void save(Inn inn) {
        pantryPersistence.save(inn.getPantry());
        roomsPersistence.save(inn.getRooms());
        rejectedRoomsPersistence.save(inn.getRejectedRooms());
        travellersPersistence.save(inn.getTravellers());
        innDao.saveCurrentNight(inn.getCurrentNight());
        this.inn = inn;
    }

    private Inn loadInn(int currentNight) {
        Pantry pantry = pantryPersistence.load();
        Rooms rooms = roomsPersistence.load();
        RejectedRooms rejectedRooms = rejectedRoomsPersistence.load();
        Travellers travellers = travellersPersistence.load();
        LastNightSummarySnapshotter snapshotter = new LastNightSummarySnapshotter(pantry, new Departures(),
                currentNight);
        return new Inn(currentNight, pantry, rooms, rejectedRooms, travellers, snapshotter);
    }

    private Inn createInn() {
        Inn newInn = new Inn();
        save(newInn);
        return newInn;
    }
}
