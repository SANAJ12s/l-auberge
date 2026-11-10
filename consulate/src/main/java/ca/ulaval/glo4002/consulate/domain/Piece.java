package ca.ulaval.glo4002.consulate.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public class Piece {

    private static final int SCALE = 2;
    private static final RoundingMode ROUNDING_MODE = RoundingMode.HALF_EVEN;

    private final BigDecimal amount;

    public Piece(BigDecimal amount) {
        validateAmount(amount);
        this.amount = amount.setScale(SCALE, ROUNDING_MODE);
    }

    public BigDecimal getAmount() {
        return amount;
    }

    private void validateAmount(BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException();
        }
    }

    public Piece add(Piece otherPiece) {
        return new Piece(this.amount.add(otherPiece.amount));
    }

    public Piece multiply(int factor) {
        return new Piece(amount.multiply(BigDecimal.valueOf(factor)));
    }

    public Piece divideBy(int units) {
        return new Piece(amount.divide(BigDecimal.valueOf(units), SCALE, ROUNDING_MODE));
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Piece otherPiece)) {
            return false;
        }
        return amount.equals(otherPiece.amount);
    }

    @Override
    public int hashCode() {
        return Objects.hash(amount);
    }
}
