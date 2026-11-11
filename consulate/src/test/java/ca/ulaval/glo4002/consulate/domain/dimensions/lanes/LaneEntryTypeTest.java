package ca.ulaval.glo4002.consulate.domain.dimensions.lanes;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.consulate.domain.Piece;
import ca.ulaval.glo4002.consulate.domain.Species;
import ca.ulaval.glo4002.consulate.domain.dimensions.HomeDimension;
import ca.ulaval.glo4002.consulate.domain.files.PassageFile;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LaneEntryTypeTest {

    private static final Piece A_CROSSING_FEE = new Piece(new BigDecimal("100.00"));
    private static final Piece A_FEE_PER_UNIT = new Piece(new BigDecimal("5.56"));
    private static final int A_MASS_KG = 120;
    private static final int NO_QUOTA = 0;
    private static final int A_PORTAL_QUOTA = 2;
    private static final int A_CURRENT_QUOTA = 200;
    private static final int HEAVY_MASS_KG = 120;
    private static final int TOO_HEAVY_MASS_KG = 90;
    private static final int LIGHT_MASS_KG = 60;
    private static final int AN_EVEN_CONVOY_QUOTA = 4;
    private static final int ITS_DEPARTURE_THRESHOLD = 2;
    private static final int AN_ODD_CONVOY_QUOTA = 5;
    private static final int ITS_ROUNDED_UP_DEPARTURE_THRESHOLD = 3;
    private static final int A_LARGE_EVEN_ENTRY_QUOTA = 21498760;
    private static final int A_LARGE_ODD_ENTRY_QUOTA = 21498761;

    private final PassageFile firstFile = createFile("EX-01", A_MASS_KG);
    private final PassageFile secondFile = createFile("EX-02", A_MASS_KG);
    private final PassageFile thirdFile = createFile("EX-03", A_MASS_KG);

    @Test
    void givenMoreFilesThanPortalQuota_whenSelectingBoardedFiles_thenSelectsFirstFilesUpToQuota() {
        List<PassageFile> boardedFiles = LaneEntryType.PORTAL.selectBoardedFiles(
                List.of(firstFile, secondFile, thirdFile), rulesWithQuota(A_PORTAL_QUOTA));

        assertEquals(List.of(firstFile, secondFile), boardedFiles);
    }

    @Test
    void givenPortalBoardedFiles_whenCalculatingQuotaUsed_thenCountsTravellers() {
        assertEquals(2, LaneEntryType.PORTAL.calculateQuotaUsed(List.of(firstFile, secondFile)));
    }

    @Test
    void givenPortal_whenCalculatingPayment_thenEachTravellerPaysTheFeePerUnit() {
        assertEquals(A_FEE_PER_UNIT, LaneEntryType.PORTAL.calculatePayment(firstFile, A_FEE_PER_UNIT));
    }

    @Test
    void givenPortal_whenGettingFeeUnit_thenIsPerTraveller() {
        assertEquals(FeeUnit.PER_TRAVELLER, LaneEntryType.PORTAL.getFeeUnit());
    }

    @Test
    void givenPortal_whenCalculatingDepartureThreshold_thenHasNone() {
        assertNull(LaneEntryType.PORTAL.calculateDepartureThreshold(rulesWithQuota(A_PORTAL_QUOTA)));
    }

    @Test
    void givenCurrentCandidateHeavierThanRemainingQuota_whenSelectingBoardedFiles_thenBoardsLighterCandidateAfterIt() {
        PassageFile heavyFile = createFile("EX-01", HEAVY_MASS_KG);
        PassageFile tooHeavyFile = createFile("EX-03", TOO_HEAVY_MASS_KG);
        PassageFile lightFile = createFile("EX-02", LIGHT_MASS_KG);

        List<PassageFile> boardedFiles = LaneEntryType.CURRENT.selectBoardedFiles(
                List.of(heavyFile, tooHeavyFile, lightFile), rulesWithQuota(A_CURRENT_QUOTA));

        assertEquals(List.of(heavyFile, lightFile), boardedFiles);
    }

    @Test
    void givenCurrentWithoutQuota_whenSelectingBoardedFiles_thenNobodyBoards() {
        List<PassageFile> boardedFiles = LaneEntryType.CURRENT.selectBoardedFiles(
                List.of(firstFile), rulesWithQuota(NO_QUOTA));

        assertEquals(List.of(), boardedFiles);
    }

    @Test
    void givenCurrentBoardedFiles_whenCalculatingQuotaUsed_thenSumsMasses() {
        PassageFile heavyFile = createFile("EX-01", HEAVY_MASS_KG);
        PassageFile lightFile = createFile("EX-02", LIGHT_MASS_KG);

        assertEquals(HEAVY_MASS_KG + LIGHT_MASS_KG,
                LaneEntryType.CURRENT.calculateQuotaUsed(List.of(heavyFile, lightFile)));
    }

    @Test
    void givenCurrent_whenCalculatingPayment_thenTravellerPaysFeePerUnitTimesMass() {
        assertEquals(new Piece(new BigDecimal("667.20")),
                LaneEntryType.CURRENT.calculatePayment(firstFile, A_FEE_PER_UNIT));
    }

    @Test
    void givenCurrent_whenGettingFeeUnit_thenIsPerKilogram() {
        assertEquals(FeeUnit.PER_KG, LaneEntryType.CURRENT.getFeeUnit());
    }

    @Test
    void givenCurrent_whenCalculatingDepartureThreshold_thenHasNone() {
        assertNull(LaneEntryType.CURRENT.calculateDepartureThreshold(rulesWithQuota(A_CURRENT_QUOTA)));
    }

    @Test
    void givenConvoyBelowItsDepartureThreshold_whenSelectingBoardedFiles_thenNobodyBoards() {
        List<PassageFile> boardedFiles = LaneEntryType.CONVOY.selectBoardedFiles(
                List.of(firstFile), rulesWithQuota(AN_EVEN_CONVOY_QUOTA));

        assertEquals(List.of(), boardedFiles);
    }

    @Test
    void givenConvoyReachingItsDepartureThreshold_whenSelectingBoardedFiles_thenConvoyDeparts() {
        List<PassageFile> boardedFiles = LaneEntryType.CONVOY.selectBoardedFiles(
                List.of(firstFile, secondFile), rulesWithQuota(AN_EVEN_CONVOY_QUOTA));

        assertEquals(List.of(firstFile, secondFile), boardedFiles);
    }

    @Test
    void givenOddConvoyQuotaAndCandidatesJustBelowHalf_whenSelectingBoardedFiles_thenNobodyBoards() {
        List<PassageFile> boardedFiles = LaneEntryType.CONVOY.selectBoardedFiles(
                List.of(firstFile, secondFile), rulesWithQuota(AN_ODD_CONVOY_QUOTA));

        assertEquals(List.of(), boardedFiles);
    }

    @Test
    void givenMoreFilesThanConvoyQuota_whenSelectingBoardedFiles_thenSelectsFirstFilesUpToQuota() {
        List<PassageFile> boardedFiles = LaneEntryType.CONVOY.selectBoardedFiles(
                List.of(firstFile, secondFile, thirdFile), rulesWithQuota(ITS_DEPARTURE_THRESHOLD));

        assertEquals(List.of(firstFile, secondFile), boardedFiles);
    }

    @Test
    void givenConvoyWithoutQuota_whenSelectingBoardedFiles_thenNobodyBoards() {
        List<PassageFile> boardedFiles = LaneEntryType.CONVOY.selectBoardedFiles(
                List.of(firstFile), rulesWithQuota(NO_QUOTA));

        assertEquals(List.of(), boardedFiles);
    }

    @Test
    void givenConvoyBoardedFiles_whenCalculatingQuotaUsed_thenCountsTravellers() {
        assertEquals(2, LaneEntryType.CONVOY.calculateQuotaUsed(List.of(firstFile, secondFile)));
    }

    @Test
    void givenConvoy_whenCalculatingPayment_thenEachTravellerPaysTheFeePerUnit() {
        assertEquals(A_FEE_PER_UNIT, LaneEntryType.CONVOY.calculatePayment(firstFile, A_FEE_PER_UNIT));
    }

    @Test
    void givenConvoy_whenGettingFeeUnit_thenIsPerTraveller() {
        assertEquals(FeeUnit.PER_TRAVELLER, LaneEntryType.CONVOY.getFeeUnit());
    }

    @Test
    void givenEvenConvoyQuota_whenCalculatingDepartureThreshold_thenIsHalfTheQuota() {
        assertEquals(A_LARGE_EVEN_ENTRY_QUOTA / 2,
                LaneEntryType.CONVOY.calculateDepartureThreshold(rulesWithQuota(A_LARGE_EVEN_ENTRY_QUOTA)));
    }

    @Test
    void givenOddConvoyQuota_whenCalculatingDepartureThreshold_thenIsHalfTheQuotaRoundedUp() {
        assertEquals(A_LARGE_ODD_ENTRY_QUOTA / 2 + 1,
                LaneEntryType.CONVOY.calculateDepartureThreshold(rulesWithQuota(A_LARGE_ODD_ENTRY_QUOTA)));
    }

    @Test
    void givenSmallOddConvoyQuota_whenCalculatingDepartureThreshold_thenIsHalfTheQuotaRoundedUp() {
        assertEquals(ITS_ROUNDED_UP_DEPARTURE_THRESHOLD,
                LaneEntryType.CONVOY.calculateDepartureThreshold(rulesWithQuota(AN_ODD_CONVOY_QUOTA)));
    }

    @Test
    void givenConvoyWithoutQuota_whenCalculatingDepartureThreshold_thenIsZero() {
        assertEquals(NO_QUOTA, LaneEntryType.CONVOY.calculateDepartureThreshold(rulesWithQuota(NO_QUOTA)));
    }

    @Test
    void givenInvalidLane_whenCalculatingDepartureThreshold_thenHasNone() {
        assertNull(LaneEntryType.INVALID.calculateDepartureThreshold(rulesWithQuota(A_PORTAL_QUOTA)));
    }

    @Test
    void givenInvalidLane_whenSelectingBoardedFiles_thenThrows() {
        EntryRules entryRules = rulesWithQuota(A_PORTAL_QUOTA);

        assertThrows(IllegalStateException.class,
                () -> LaneEntryType.INVALID.selectBoardedFiles(List.of(firstFile), entryRules));
    }

    @Test
    void givenInvalidLane_whenCalculatingQuotaUsed_thenThrows() {
        assertThrows(IllegalStateException.class, () -> LaneEntryType.INVALID.calculateQuotaUsed(List.of(firstFile)));
    }

    @Test
    void givenInvalidLane_whenCalculatingPayment_thenThrows() {
        assertThrows(IllegalStateException.class,
                () -> LaneEntryType.INVALID.calculatePayment(firstFile, A_FEE_PER_UNIT));
    }

    @Test
    void givenInvalidLane_whenGettingFeeUnit_thenThrows() {
        assertThrows(IllegalStateException.class, LaneEntryType.INVALID::getFeeUnit);
    }

    private EntryRules rulesWithQuota(int entryQuota) {
        return new EntryRules(entryQuota, A_CROSSING_FEE);
    }

    private PassageFile createFile(String existenceNumber, int massKg) {
        return new PassageFile(existenceNumber, 1, HomeDimension.SALARIA, massKg, Species.QUIDAM, 1);
    }
}
