package ca.ulaval.glo4002.inn.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PieceTest {

    private static final float AN_AMOUNT = 67;
    private static final float ANOTHER_AMOUNT = 911;
    private static final float A_VALID_AMOUNT = 50;
    private static final float AN_INVALID_AMOUNT = -50;
    private static final float NO_AMOUNT = 0;

    private Piece piece;

    @BeforeEach
    public void setUp() {
        piece = new Piece(AN_AMOUNT);
    }

    @Test
    void givenNegativeAmount_whenCreatingPiece_thenThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> new Piece(AN_INVALID_AMOUNT));
    }

    @Test
    void givenValidAmount_whenCreatingPiece_thenDoesNotThrow() {
        assertDoesNotThrow(() -> new Piece(A_VALID_AMOUNT));
    }

    @Test
    void givenZeroAmount_whenCreatingPiece_thenDoesNotThrow() {
        assertDoesNotThrow(() -> new Piece(NO_AMOUNT));
    }

    @Test
    void givenTwoPieces_whenAdding_thenAmountIsTheSum() {
        Piece anotherPiece = new Piece(ANOTHER_AMOUNT);

        Piece result = piece.add(anotherPiece);

        assertEquals(AN_AMOUNT + ANOTHER_AMOUNT, result.getAmount());
    }

    @Test
    void givenSmallerPiece_whenSubtracting_thenAmountIsTheDifference() {
        Piece smallerPiece = new Piece(AN_AMOUNT - 1);

        Piece result = piece.subtract(smallerPiece);

        assertEquals(1, result.getAmount());
    }

    @Test
    void givenSameAmount_whenSubtracting_thenAmountIsZero() {
        Piece sameAmountPiece = new Piece(AN_AMOUNT);

        Piece result = piece.subtract(sameAmountPiece);

        assertEquals(NO_AMOUNT, result.getAmount());
    }

    @Test
    void givenBiggerPiece_whenSubtracting_thenThrowsIllegalArgumentException() {
        Piece biggerPiece = new Piece(AN_AMOUNT + 1);

        System.out.println(biggerPiece.getAmount());

        assertThrows(IllegalArgumentException.class, () -> piece.subtract(biggerPiece));
    }

}
