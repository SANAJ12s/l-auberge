package ca.ulaval.glo4002.inn.interfaces.rest.dto.response;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class ReserveResponse {

    public String foodType;
    public int demand;
    public List<String> cooks;
    public int capacity;
    public String freshnessKeeper;
    public int stockAtServiceTime;

    @JsonCreator
    public ReserveResponse(@JsonProperty(value = "foodType", required = true) String foodType,
            @JsonProperty(value = "demand", required = true) int demand,
            @JsonProperty(value = "cooks", required = true) List<String> cooks,
            @JsonProperty(value = "capacity", required = true) int capacity,
            @JsonProperty(value = "freshnessKeeper") String freshnessKeeper,
            @JsonProperty(value = "stockAtServiceTime", required = true) int stockAtServiceTime) {
        this.foodType = foodType;
        this.demand = demand;
        this.cooks = cooks;
        this.capacity = capacity;
        this.freshnessKeeper = freshnessKeeper;
        this.stockAtServiceTime = stockAtServiceTime;
    }
}
