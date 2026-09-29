package ca.ulaval.glo4002.inn.domain.pantry;

import java.util.ArrayList;
import java.util.List;

public class Pantry {

    private List<ProcessedOrder> orders;
    private List<FoodReserve> foodReserves;

    public Pantry() {

        this.orders = new ArrayList<>();
    }

    public void addOrder(ProcessedOrder order) {
        this.orders.add(order);
    }

    public List<ProcessedOrder> getOrders() {
        return orders;
    }
}
