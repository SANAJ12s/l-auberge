package ca.ulaval.glo4002.inn.domain;

public class Piece {

    private final double amount;

    public Piece(double amount) {
        validateAmount(amount);
        this.amount = (double) Math.round(amount * 100) / 100;
    }

    public double getAmount() {
        return amount;
    }

    private void validateAmount(double amount) {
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
