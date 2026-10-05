package ca.ulaval.glo4002.inn.interfaces.rest.mappers;

import java.util.List;

import ca.ulaval.glo4002.inn.domain.pantry.Subscription;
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
}
