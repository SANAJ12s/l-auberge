package ca.ulaval.glo4002.inn.interfaces.rest.dto.response.travellers;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class StayResponse {

    public String status;
    public int reservedAtNight;
    @JsonProperty("package")
    public String packageName;
    public int nights;
    public Integer roomNumber;
    public Integer firstNight;
    public Integer lastNight;
    public String refusalReason;
    public BigDecimal totalBilledAmount;

    @JsonCreator
    public StayResponse(
            @JsonProperty(value = "status", required = true) String status,
            @JsonProperty(value = "reservedAtNight", required = true) int reservedAtNight,
            @JsonProperty(value = "package", required = true) String packageName,
            @JsonProperty(value = "nights", required = true) int nights,
            @JsonProperty(value = "roomNumber", required = true) Integer roomNumber,
            @JsonProperty(value = "firstNight", required = true) Integer firstNight,
            @JsonProperty(value = "lastNight", required = true) Integer lastNight,
            @JsonProperty("refusalReason") String refusalReason,
            @JsonProperty(value = "totalBilledAmount", required = true) BigDecimal totalBilledAmount) {
        this.status = status;
        this.reservedAtNight = reservedAtNight;
        this.packageName = packageName;
        this.nights = nights;
        this.roomNumber = roomNumber;
        this.firstNight = firstNight;
        this.lastNight = lastNight;
        this.refusalReason = refusalReason;
        this.totalBilledAmount = totalBilledAmount;
    }
}
