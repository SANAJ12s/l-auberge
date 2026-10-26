package ca.ulaval.glo4002.consulate.domain;

public class Piece {
    private final float amount;

    public Piece(float amount) {
        validateAmount(amount);
        this.amount = (float) Math.round(amount * 100) / 100;
    }

    public float getAmount() {
        return amount;
    }

    private void validateAmount(float amount) {
        if (amount < 0) {
            throw new IllegalArgumentException();
        }
    }

    public Piece add(Piece otherPiece) {
        return new Piece(this.amount + otherPiece.amount);
    }

    public Piece subtract(Piece otherPiece) {
        return new Piece(this.amount - otherPiece.amount);
    }
}

