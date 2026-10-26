package ca.ulaval.glo4002.inn.infrastructure.sql.pantry;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import ca.ulaval.glo4002.inn.domain.pantry.FoodReserve;
import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.pantry.Pantry;
import ca.ulaval.glo4002.inn.domain.pantry.ProcessedOrder;
import ca.ulaval.glo4002.inn.domain.pantry.Shipment;
import ca.ulaval.glo4002.inn.domain.pantry.Subscription;
import ca.ulaval.glo4002.inn.domain.pantry.SubscriptionStatus;

public class PantryPersistenceMapper {

    public Pantry toDomain(List<FoodReserveRow> reserveRows, List<ShipmentRow> shipmentRows,
            List<ProcessedOrderRow> orderRows, List<SubscriptionRow> subscriptionRows) {
        Map<FoodType, FoodReserve> reserves = new EnumMap<>(FoodType.class);
        for (FoodReserveRow reserveRow : reserveRows) {
            FoodReserve reserve = toFoodReserve(reserveRow, shipmentRows);
            reserves.put(reserve.getFoodType(), reserve);
        }
        List<ProcessedOrder> orders = orderRows.stream().map(PantryPersistenceMapper::toProcessedOrder).toList();
        List<Subscription> subscriptions = subscriptionRows.stream()
                .map(PantryPersistenceMapper::toSubscription)
                .toList();
        return new Pantry(reserves, orders, subscriptions);
    }

    public List<FoodReserveRow> toFoodReserveRows(Pantry pantry) {
        return pantry.getFoodReserves().values().stream().map(PantryPersistenceMapper::toFoodReserveRow).toList();
    }

    public List<ShipmentRow> toShipmentRows(Pantry pantry) {
        return pantry.getFoodReserves().values().stream().flatMap(PantryPersistenceMapper::shipmentRowsOf).toList();
    }

    public List<ProcessedOrderRow> toProcessedOrderRows(Pantry pantry) {
        return pantry.getOrders().stream().map(PantryPersistenceMapper::toProcessedOrderRow).toList();
    }

    public List<SubscriptionRow> toSubscriptionRows(Pantry pantry) {
        return pantry.getSubscriptions().stream().map(PantryPersistenceMapper::toSubscriptionRow).toList();
    }

    private static FoodReserve toFoodReserve(FoodReserveRow row, List<ShipmentRow> shipmentRows) {
        List<Shipment> shipments = shipmentRows.stream()
                .filter(shipmentRow -> shipmentRow.foodType().equals(row.foodType()))
                .map(PantryPersistenceMapper::toShipment)
                .toList();
        return new FoodReserve(FoodType.valueOf(row.foodType()), row.maxCapacity(), shipments,
                row.stockedQuantity(), row.totalDiscarded(), row.totalOverflowed());
    }

    private static Shipment toShipment(ShipmentRow row) {
        return new Shipment(row.quantity(), row.stockedAtNight(), row.discardedAtNight());
    }

    private static ProcessedOrder toProcessedOrder(ProcessedOrderRow row) {
        return new ProcessedOrder(FoodType.valueOf(row.foodType()), row.quantity(), row.orderedAtNight(),
                row.deliveryNight());
    }

    private static Subscription toSubscription(SubscriptionRow row) {
        return new Subscription(row.name(), FoodType.valueOf(row.foodType()), row.quantity(), row.period(),
                SubscriptionStatus.valueOf(row.status()), row.refusalReason(), row.nextDeliveryNight());
    }

    private static FoodReserveRow toFoodReserveRow(FoodReserve reserve) {
        return new FoodReserveRow(reserve.getFoodType().name(), reserve.getMaxCapacity(),
                reserve.getStockedQuantity(), reserve.getTotalDiscarded(), reserve.getTotalOverflowed());
    }

    private static Stream<ShipmentRow> shipmentRowsOf(FoodReserve reserve) {
        String foodType = reserve.getFoodType().name();
        return reserve.getShipments().stream().map(shipment -> toShipmentRow(foodType, shipment));
    }

    private static ShipmentRow toShipmentRow(String foodType, Shipment shipment) {
        return new ShipmentRow(foodType, shipment.getQuantity(), shipment.getStockedAtNight(),
                shipment.getDiscardedAtNight());
    }

    private static ProcessedOrderRow toProcessedOrderRow(ProcessedOrder order) {
        return new ProcessedOrderRow(order.foodType().name(), order.quantity(), order.orderedAtNight(),
                order.deliveryNight());
    }

    private static SubscriptionRow toSubscriptionRow(Subscription subscription) {
        return new SubscriptionRow(subscription.getName(), subscription.getFoodType().name(),
                subscription.getQuantity(), subscription.getPeriod(), subscription.getStatus().name(),
                subscription.getRefusalReason(), subscription.getNextDeliveryNight());
    }
}
