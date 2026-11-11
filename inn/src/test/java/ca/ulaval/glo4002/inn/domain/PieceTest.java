package ca.ulaval.glo4002.inn.domain;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PieceTest {

    private static final BigDecimal AN_AMOUNT = new BigDecimal(67);
    private static final BigDecimal ANOTHER_AMOUNT = new BigDecimal(911);
    private static final BigDecimal A_VALID_AMOUNT = new BigDecimal(50);
    private static final BigDecimal AN_INVALID_AMOUNT = new BigDecimal(-50);
    private static final BigDecimal NO_AMOUNT = new BigDecimal("0.00");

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

        assertEquals(AN_AMOUNT.add(ANOTHER_AMOUNT).setScale(2), result.getAmount());
    }

    @Test
    void givenSmallerPiece_whenSubtracting_thenAmountIsTheDifference() {
        Piece smallerPiece = new Piece(AN_AMOUNT.subtract(BigDecimal.ONE));

        Piece result = piece.subtract(smallerPiece);

        assertEquals(new BigDecimal("1.00"), result.getAmount());
    }

    @Test
    void givenSameAmount_whenSubtracting_thenAmountIsZero() {
        Piece sameAmountPiece = new Piece(AN_AMOUNT);

        Piece result = piece.subtract(sameAmountPiece);

        assertEquals(NO_AMOUNT, result.getAmount());
    }

    @Test
    void givenBiggerPiece_whenSubtracting_thenThrowsIllegalArgumentException() {
        Piece biggerPiece = new Piece(AN_AMOUNT.add(BigDecimal.ONE));

        assertThrows(IllegalArgumentException.class, () -> piece.subtract(biggerPiece));
    }
}
