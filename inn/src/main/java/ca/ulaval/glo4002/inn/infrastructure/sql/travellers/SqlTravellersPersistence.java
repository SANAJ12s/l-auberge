package ca.ulaval.glo4002.inn.infrastructure.sql.travellers;

import ca.ulaval.glo4002.inn.domain.travellers.Travellers;

public class SqlTravellersPersistence {

    private final TravellerDao travellerDao;
    private final StayDao stayDao;
    private final TravellersPersistenceMapper mapper;

    public SqlTravellersPersistence(TravellerDao travellerDao, StayDao stayDao, TravellersPersistenceMapper mapper) {
        this.travellerDao = travellerDao;
        this.stayDao = stayDao;
        this.mapper = mapper;
    }

    public Travellers load() {
        return mapper.toDomain(travellerDao.findAll(), stayDao.findAll());
    }

    public void save(Travellers travellers) {
        stayDao.deleteAll();
        travellerDao.deleteAll();
        travellerDao.insertAll(mapper.toTravellerRows(travellers));
        stayDao.insertAll(mapper.toStayRows(travellers));
    }
}
