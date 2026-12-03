package ca.ulaval.glo4002.inn.domain.travellers.stays.amenities;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.inn.domain.Piece;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class NightlyRateTest {

    private static final BigDecimal HALF = new BigDecimal("0.5");
    private static final BigDecimal A_QUARTER_MORE = new BigDecimal("1.25");

    @Test
    void givenSubCentRates_whenAdd_thenTheSumKeepsFullPrecision() {
        NightlyRate halfACent = rateOf("0.01").multiply(HALF);

        NightlyRate sum = halfACent.add(halfACent);

        assertEquals(piece("0.01"), sum.toPiece());
    }

    @Test
    void givenSubCentRates_whenSubtract_thenTheDifferenceKeepsFullPrecision() {
        NightlyRate oneAndAHalfCent = rateOf("0.03").multiply(HALF);
        NightlyRate halfACent = rateOf("0.01").multiply(HALF);

        NightlyRate difference = oneAndAHalfCent.subtract(halfACent);

        assertEquals(piece("0.01"), difference.toPiece());
    }

    @Test
    void givenARateRoundedTooEarly_whenMultipliedAgain_thenTheHiddenDifferenceBecomesVisible() {
        NightlyRate exactRate = rateOf("150").multiply(A_QUARTER_MORE).multiply(A_QUARTER_MORE);
        NightlyRate rateRoundedTooEarly = new NightlyRate(exactRate.toPiece());

        NightlyRate exactResult = exactRate.multiply(A_QUARTER_MORE);
        NightlyRate resultRoundedTooEarly = rateRoundedTooEarly.multiply(A_QUARTER_MORE);

        assertEquals(rateRoundedTooEarly.toPiece(), exactRate.toPiece());
        assertEquals(piece("292.97"), exactResult.toPiece());
        assertEquals(piece("292.98"), resultRoundedTooEarly.toPiece());
    }

    @Test
    void givenAnExactHalfCent_whenToPiece_thenRoundsHalfEven() {
        NightlyRate twelveAndAHalfCents = rateOf("0.25").multiply(HALF);

        Piece piece = twelveAndAHalfCents.toPiece();

        assertEquals(piece("0.12"), piece);
    }

    @Test
    void givenALargerRate_whenSubtract_thenThrowsIllegalArgumentException() {
        NightlyRate smallerRate = rateOf("10");
        NightlyRate largerRate = rateOf("10.01");

        assertThrows(IllegalArgumentException.class, () -> smallerRate.subtract(largerRate));
    }

    @Test
    void givenNoPiece_whenCreatingARate_thenThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> new NightlyRate(null));
    }

    @Test
    void givenTheSameValueAtDifferentScales_whenComparing_thenRatesAreEqualWithTheSameHashCode() {
        NightlyRate rateAtScaleThree = rateOf("3").multiply(HALF);
        NightlyRate rateAtScaleTwo = rateOf("1.5");

        assertEquals(rateAtScaleTwo, rateAtScaleThree);
        assertEquals(rateAtScaleTwo.hashCode(), rateAtScaleThree.hashCode());
    }

    private NightlyRate rateOf(String amount) {
        return new NightlyRate(piece(amount));
    }

    private Piece piece(String amount) {
        return new Piece(new BigDecimal(amount));
    }
}
