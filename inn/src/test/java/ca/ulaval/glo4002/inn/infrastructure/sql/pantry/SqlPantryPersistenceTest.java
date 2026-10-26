package ca.ulaval.glo4002.inn.infrastructure.sql.pantry;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.pantry.Pantry;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SqlPantryPersistenceTest {

    private static final String A_FOOD_TYPE = "PLANT";
    private static final List<FoodReserveRow> SOME_RESERVE_ROWS = List.of(
            new FoodReserveRow(A_FOOD_TYPE, 40, 12, 5, 3));
    private static final List<ShipmentRow> SOME_SHIPMENT_ROWS = List.of(new ShipmentRow(A_FOOD_TYPE, 12, 1, null));
    private static final List<ProcessedOrderRow> SOME_ORDER_ROWS = List.of(
            new ProcessedOrderRow(A_FOOD_TYPE, 12, 3, 5));
    private static final List<SubscriptionRow> SOME_SUBSCRIPTION_ROWS = List.of(
            new SubscriptionRow("Verger", A_FOOD_TYPE, 5, 2, "ACTIVE", null, 7));

    @Mock
    private FoodReserveDao foodReserveDao;

    @Mock
    private ShipmentDao shipmentDao;

    @Mock
    private ProcessedOrderDao processedOrderDao;

    @Mock
    private SubscriptionDao subscriptionDao;

    @Mock
    private PantryPersistenceMapper mapper;

    @InjectMocks
    private SqlPantryPersistence persistence;

    private Pantry pantry;

    @BeforeEach
    void setUp() {
        pantry = new Pantry();
    }

    @Test
    void whenLoad_thenReturnsPantryMappedFromAllRows() {
        when(foodReserveDao.findAll()).thenReturn(SOME_RESERVE_ROWS);
        when(shipmentDao.findAll()).thenReturn(SOME_SHIPMENT_ROWS);
        when(processedOrderDao.findAll()).thenReturn(SOME_ORDER_ROWS);
        when(subscriptionDao.findAll()).thenReturn(SOME_SUBSCRIPTION_ROWS);
        when(mapper.toDomain(SOME_RESERVE_ROWS, SOME_SHIPMENT_ROWS, SOME_ORDER_ROWS, SOME_SUBSCRIPTION_ROWS))
                .thenReturn(pantry);

        Pantry loadedPantry = persistence.load();

        assertSame(pantry, loadedPantry);
    }

    @Test
    void whenSave_thenDeletesShipmentsReservesOrdersSubscriptionsThenInsertsReservesShipmentsOrdersSubscriptions() {
        when(mapper.toFoodReserveRows(pantry)).thenReturn(SOME_RESERVE_ROWS);
        when(mapper.toShipmentRows(pantry)).thenReturn(SOME_SHIPMENT_ROWS);
        when(mapper.toProcessedOrderRows(pantry)).thenReturn(SOME_ORDER_ROWS);
        when(mapper.toSubscriptionRows(pantry)).thenReturn(SOME_SUBSCRIPTION_ROWS);

        persistence.save(pantry);

        InOrder inOrder = inOrder(foodReserveDao, shipmentDao, processedOrderDao, subscriptionDao);
        inOrder.verify(shipmentDao).deleteAll();
        inOrder.verify(foodReserveDao).deleteAll();
        inOrder.verify(processedOrderDao).deleteAll();
        inOrder.verify(subscriptionDao).deleteAll();
        inOrder.verify(foodReserveDao).insertAll(SOME_RESERVE_ROWS);
        inOrder.verify(shipmentDao).insertAll(SOME_SHIPMENT_ROWS);
        inOrder.verify(processedOrderDao).insertAll(SOME_ORDER_ROWS);
        inOrder.verify(subscriptionDao).insertAll(SOME_SUBSCRIPTION_ROWS);
    }
}
