package ca.ulaval.glo4002.inn.domain.travellers.stays.amenities;

import java.math.BigDecimal;

import ca.ulaval.glo4002.inn.domain.Piece;

public final class NightlyRate {

    private final BigDecimal amount;

    public NightlyRate(Piece rate) {
        this(rate.getAmount());
    }

    private NightlyRate(BigDecimal amount) {
        this.amount = amount;
    }

    public NightlyRate add(NightlyRate other) {
        return new NightlyRate(amount.add(other.amount));
    }

    public NightlyRate subtract(NightlyRate other) {
        return new NightlyRate(amount.subtract(other.amount));
    }

    public NightlyRate multiply(BigDecimal factor) {
        return new NightlyRate(amount.multiply(factor));
    }

    public Piece toPiece() {
        return new Piece(amount);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof NightlyRate otherRate)) {
            return false;
        }
        return amount.compareTo(otherRate.amount) == 0;
    }

    @Override
    public int hashCode() {
        return amount.stripTrailingZeros().hashCode();
    }
}
