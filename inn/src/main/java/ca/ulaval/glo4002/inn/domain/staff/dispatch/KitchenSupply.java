package ca.ulaval.glo4002.inn.domain.staff.dispatch;

public interface KitchenSupply {

    PantryStatus statusAt(int night);

    void prepareService(KitchenAssignment kitchenAssignment);
}
