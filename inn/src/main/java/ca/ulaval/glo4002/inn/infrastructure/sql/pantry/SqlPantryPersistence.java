package ca.ulaval.glo4002.inn.infrastructure.sql.pantry;

import ca.ulaval.glo4002.inn.domain.pantry.Pantry;

public class SqlPantryPersistence {

    private final FoodReserveDao foodReserveDao;
    private final ShipmentDao shipmentDao;
    private final ProcessedOrderDao processedOrderDao;
    private final SubscriptionDao subscriptionDao;
    private final PantryPersistenceMapper mapper;

    public SqlPantryPersistence(FoodReserveDao foodReserveDao, ShipmentDao shipmentDao,
            ProcessedOrderDao processedOrderDao, SubscriptionDao subscriptionDao, PantryPersistenceMapper mapper) {
        this.foodReserveDao = foodReserveDao;
        this.shipmentDao = shipmentDao;
        this.processedOrderDao = processedOrderDao;
        this.subscriptionDao = subscriptionDao;
        this.mapper = mapper;
    }

    public Pantry load() {
        return mapper.toDomain(foodReserveDao.findAll(), shipmentDao.findAll(), processedOrderDao.findAll(),
                subscriptionDao.findAll());
    }

    public void save(Pantry pantry) {
        shipmentDao.deleteAll();
        foodReserveDao.deleteAll();
        processedOrderDao.deleteAll();
        subscriptionDao.deleteAll();
        foodReserveDao.insertAll(mapper.toFoodReserveRows(pantry));
        shipmentDao.insertAll(mapper.toShipmentRows(pantry));
        processedOrderDao.insertAll(mapper.toProcessedOrderRows(pantry));
        subscriptionDao.insertAll(mapper.toSubscriptionRows(pantry));
    }
}
