package ca.ulaval.glo4002.consulate.domain.dimensions.lanes;

import java.math.BigDecimal;
import java.util.Objects;

public class EntryRules {

    private Integer entryQuota;
    private BigDecimal crossingFee;

    public EntryRules(Integer entryQuota, BigDecimal crossingFee) {
        this.entryQuota = entryQuota;
        this.crossingFee = Objects.requireNonNull(crossingFee);
    }

    public Integer getEntryQuota() {
        return entryQuota;
    }

    public BigDecimal getCrossingFee() {
        return crossingFee;
    }

    public void setEntryQuota(Integer entryQuota) {
        this.entryQuota = entryQuota;
    }

    public void setCrossingFee(BigDecimal crossingFee) {
        this.crossingFee = crossingFee;
    }

    public Integer calculateThreshold() {
        int halfQuota = entryQuota / 2;
        if (entryQuota % 2 != 0) {
            halfQuota++;
        }

        return halfQuota;
    }

    public BigDecimal calculateCrossingFeeByTraveller(int amountOfTravellers) {
        return crossingFee.divide(BigDecimal.valueOf(amountOfTravellers));
    }

    public BigDecimal calculateCrossingFeeByWeight(int totalWeight) {
        return crossingFee.divide(BigDecimal.valueOf(totalWeight));
    }
}
