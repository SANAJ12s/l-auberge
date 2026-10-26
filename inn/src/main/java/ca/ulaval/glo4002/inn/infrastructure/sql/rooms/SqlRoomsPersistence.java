package ca.ulaval.glo4002.inn.infrastructure.sql.rooms;

import ca.ulaval.glo4002.inn.domain.rooms.Rooms;

public class SqlRoomsPersistence {

    private final RoomDao roomDao;
    private final OccupantDao occupantDao;
    private final RoomsPersistenceMapper mapper;

    public SqlRoomsPersistence(RoomDao roomDao, OccupantDao occupantDao, RoomsPersistenceMapper mapper) {
        this.roomDao = roomDao;
        this.occupantDao = occupantDao;
        this.mapper = mapper;
    }

    public Rooms load() {
        return mapper.toDomain(roomDao.findAll(), occupantDao.findAll());
    }

    public void save(Rooms rooms) {
        occupantDao.deleteAll();
        roomDao.deleteAll();
        roomDao.insertAll(mapper.toRoomRows(rooms));
        occupantDao.insertAll(mapper.toOccupantRows(rooms));
    }
}
