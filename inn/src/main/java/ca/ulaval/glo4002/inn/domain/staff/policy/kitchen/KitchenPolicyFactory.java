package ca.ulaval.glo4002.inn.domain.staff.policy.kitchen;

public class KitchenPolicyFactory {

    public KitchenPolicyStrategy createKitchenStrategy(KitchenPolicyTypes freshnessPolicy) {
        return switch (freshnessPolicy) {
            case FRESHNESS_FIRST -> new FreshnessFirstStrategy();
            case SERVICE_FIRST -> new ServiceFirstStrategy();
        };
    }
}
