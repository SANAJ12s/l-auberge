package ca.ulaval.glo4002.consulate.domain;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PieceTest {

    private static final Piece TEN_DOLLARS_ONE_CENT = new Piece(new BigDecimal("10.01"));
    private static final Piece TEN_DOLLARS_THREE_CENTS = new Piece(new BigDecimal("10.03"));
    private static final Piece A_FEE_PER_KG = new Piece(new BigDecimal("5.56"));
    private static final int A_MASS_KG = 120;
    private static final int TWO_UNITS = 2;
    private static final int THREE_UNITS = 3;

    @Test
    void givenSameAmountWithDifferentScales_whenComparing_thenPiecesAreEqual() {
        assertEquals(new Piece(new BigDecimal("100")), new Piece(new BigDecimal("100.00")));
    }

    @Test
    void givenSameAmountWithDifferentScales_whenHashing_thenHashCodesAreEqual() {
        assertEquals(new Piece(new BigDecimal("100")).hashCode(), new Piece(new BigDecimal("100.00")).hashCode());
    }

    @Test
    void givenAmountWithThreeDecimals_whenCreatingPiece_thenRoundsToNearestEvenCent() {
        Piece piece = new Piece(new BigDecimal("12.345"));

        assertEquals(new BigDecimal("12.34"), piece.getAmount());
    }

    @Test
    void givenNegativeAmount_whenCreatingPiece_thenThrows() {
        assertThrows(IllegalArgumentException.class, () -> new Piece(new BigDecimal("-0.01")));
    }

    @Test
    void whenAddingPieces_thenReturnsSum() {
        Piece sum = TEN_DOLLARS_ONE_CENT.add(TEN_DOLLARS_THREE_CENTS);

        assertEquals(new Piece(new BigDecimal("20.04")), sum);
    }

    @Test
    void whenMultiplyingByAnInteger_thenReturnsProduct() {
        Piece product = A_FEE_PER_KG.multiply(A_MASS_KG);

        assertEquals(new Piece(new BigDecimal("667.20")), product);
    }

    @Test
    void givenExactDivision_whenDividingByUnits_thenReturnsQuotient() {
        Piece quotient = new Piece(new BigDecimal("100.00")).divideBy(TWO_UNITS);

        assertEquals(new Piece(new BigDecimal("50.00")), quotient);
    }

    @Test
    void givenRepeatingQuotient_whenDividingByUnits_thenRoundsToTheCent() {
        Piece quotient = new Piece(new BigDecimal("100.00")).divideBy(THREE_UNITS);

        assertEquals(new Piece(new BigDecimal("33.33")), quotient);
    }

    @Test
    void givenQuotientHalfwayWithEvenCent_whenDividingByUnits_thenRoundsDownToEvenCent() {
        Piece quotient = TEN_DOLLARS_ONE_CENT.divideBy(TWO_UNITS);

        assertEquals(new Piece(new BigDecimal("5.00")), quotient);
    }

    @Test
    void givenQuotientHalfwayWithOddCent_whenDividingByUnits_thenRoundsUpToEvenCent() {
        Piece quotient = TEN_DOLLARS_THREE_CENTS.divideBy(TWO_UNITS);

        assertEquals(new Piece(new BigDecimal("5.02")), quotient);
    }
}
