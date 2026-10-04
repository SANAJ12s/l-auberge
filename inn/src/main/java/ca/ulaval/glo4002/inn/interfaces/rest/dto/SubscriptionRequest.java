package ca.ulaval.glo4002.inn.interfaces.rest.dto;

import jakarta.validation.constraints.NotBlank;

public class SubscriptionRequest {

    @NotBlank
    public String subscriptionName;
    @NotBlank
    public String foodType;
    @NotBlank
    public int quantity;
    @NotBlank
    public int period;
}
