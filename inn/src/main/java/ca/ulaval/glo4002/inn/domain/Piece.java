package ca.ulaval.glo4002.inn.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class Piece {

    private final BigDecimal amount;

    public Piece(BigDecimal amount) {
        validateAmount(amount);
        this.amount = amount.setScale(2, RoundingMode.HALF_EVEN);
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

    public Piece subtract(Piece otherPiece) {
        return new Piece(this.amount.subtract(otherPiece.amount));
    }

    public Piece multiply(BigDecimal multiplier) {
        return new Piece(this.amount.multiply(multiplier));
    }
}
