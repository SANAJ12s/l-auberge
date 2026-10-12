package ca.ulaval.glo4002.inn.interfaces.rest.mappers;

import java.util.List;

import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.pantry.OrderAction;
import ca.ulaval.glo4002.inn.domain.pantry.ProcessedOrder;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.request.OrderRequest;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.pantry.OrderResponse;

public class OrderMapper {

    public List<OrderResponse> toResponse(List<ProcessedOrder> orders) {
        return orders.stream().map(OrderMapper::toResponse).toList();
    }

    private static OrderResponse toResponse(ProcessedOrder order) {
        return new OrderResponse(
                order.foodType(),
                order.quantity(),
                order.orderedAtNight(),
                order.deliveryNight());
    }

    public OrderAction toDomain(OrderRequest request) {
        return new OrderAction(
                FoodType.fromString(request.foodType),
                request.quantity,
                request.deliveryDelay);
    }

}
