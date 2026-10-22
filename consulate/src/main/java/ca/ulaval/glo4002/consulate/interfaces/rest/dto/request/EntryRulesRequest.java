package ca.ulaval.glo4002.consulate.interfaces.rest.dto.request;

import java.math.BigDecimal;

public class EntryRulesRequest {

    private int entryQuota;
    private BigDecimal crossingFee;

    public EntryRulesRequest() {
    }

    public int getEntryQuota() {
        return entryQuota;
    }

    public void setEntryQuota(int entryQuota) {
        this.entryQuota = entryQuota;
    }

    public BigDecimal getCrossingFee() {
        return crossingFee;
    }

    public void setCrossingFee(BigDecimal crossingFee) {
        this.crossingFee = crossingFee;
    }
}
