package ca.ulaval.glo4002.inn.infrastructure.sql.rooms.rejections;

import ca.ulaval.glo4002.inn.domain.rooms.rejections.RejectedRooms;

public class SqlRejectedRoomsPersistence {

    private final RejectedRoomDao dao;
    private final RejectedRoomsPersistenceMapper mapper;

    public SqlRejectedRoomsPersistence(RejectedRoomDao dao, RejectedRoomsPersistenceMapper mapper) {
        this.dao = dao;
        this.mapper = mapper;
    }

    public RejectedRooms load() {
        return mapper.toDomain(dao.findAll());
    }

    public void save(RejectedRooms rejectedRooms) {
        dao.deleteAll();
        dao.insertAll(mapper.toRows(rejectedRooms));
    }
}
