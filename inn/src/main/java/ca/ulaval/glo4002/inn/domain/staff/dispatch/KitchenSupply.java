package ca.ulaval.glo4002.inn.domain.staff.dispatch;

public interface KitchenSupply extends Workplace {

    PantryStatus statusAt(int night);

    void prepare(KitchenAssignment assignment);
}
