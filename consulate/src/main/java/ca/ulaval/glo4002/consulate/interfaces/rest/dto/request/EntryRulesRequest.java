package ca.ulaval.glo4002.consulate.interfaces.rest.dto.request;

import ca.ulaval.glo4002.consulate.domain.Piece;


public class EntryRulesRequest {

    private int entryQuota;
    private float crossingFee;

    public EntryRulesRequest() {
    }

    public int getEntryQuota() {
        return entryQuota;
    }

    public void setEntryQuota(int entryQuota) {
        this.entryQuota = entryQuota;
    }

    public float getCrossingFee() {
        return crossingFee;
    }

    public void setCrossingFee(float crossingFee) {
        this.crossingFee = crossingFee;
    }
}
