package ca.ulaval.glo4002.inn.interfaces.rest.mappers;

import java.util.List;

import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.pantry.Subscription;
import ca.ulaval.glo4002.inn.domain.pantry.actions.CancelSubscriptionAction;
import ca.ulaval.glo4002.inn.domain.pantry.actions.SubscribeAction;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.request.SubscriptionRequest;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.pantry.SubscriptionResponse;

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
                subscription.getRefusalReason() != null
                        ? subscription.getRefusalReason().toString()
                        : null,
                subscription.getNextDeliveryNight());
    }

    public SubscribeAction toAction(SubscriptionRequest request) {
        return new SubscribeAction(
                request.subscriptionName(),
                FoodType.fromString(request.foodType()),
                request.quantity(),
                request.period());
    }

    public CancelSubscriptionAction toAction(String subscriptionName) {
        return new CancelSubscriptionAction(subscriptionName);
    }
}
