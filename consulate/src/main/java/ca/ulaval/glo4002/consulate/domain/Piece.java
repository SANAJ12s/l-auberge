package ca.ulaval.glo4002.consulate.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;

public record Piece (BigDecimal amount) {

    public Piece {
        validateAmount(amount);
        amount = amount.setScale(2, RoundingMode.HALF_UP);
    }

    private void validateAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException();
        }
    }

    public Piece add(Piece otherPiece) {
        return new Piece(this.amount.add(otherPiece.amount));
    }

    public Piece subtract(Piece otherPiece) {
        return new Piece(this.amount.subtract(otherPiece.amount));
    }

    public float toFloat() {
        return amount.floatValue();
    }

    public Piece divide(int number) {
        return new Piece(this.amount.divide(BigDecimal.valueOf(number), RoundingMode.HALF_UP));
    }
}

