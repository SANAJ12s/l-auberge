package ca.ulaval.glo4002.inn.interfaces.rest.mappers;

import java.util.List;

import ca.ulaval.glo4002.inn.domain.pantry.CancelSubscriptionAction;
import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.pantry.Subscription;
import ca.ulaval.glo4002.inn.domain.pantry.SubscriptionAction;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.SubscriptionRequest;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.SubscriptionResponse;

public class SubscriptionMapper {

    public List<SubscriptionResponse> toResponse(List<Subscription> subscriptions) {
        return subscriptions.stream().map(SubscriptionMapper::toResponse).toList();
    }

    private static SubscriptionResponse toResponse(Subscription subscription) {
        return new SubscriptionResponse(
                subscription.getName(),
                subscription.getFoodType().toString(),
                subscription.getQuantity(),
                subscription.getPeriod(),
                subscription.getStatus().toString(),
                subscription.getRefusalReason(),
                subscription.getNextDeliveryNight());
    }

    public SubscriptionAction toDomain(SubscriptionRequest request) {
        return new SubscriptionAction(
                request.subscriptionName,
                FoodType.fromString(request.foodType),
                request.quantity,
                request.period);
    }

    public CancelSubscriptionAction toCancellation(String subscriptionName) {
        return new CancelSubscriptionAction(subscriptionName);
    }
}
