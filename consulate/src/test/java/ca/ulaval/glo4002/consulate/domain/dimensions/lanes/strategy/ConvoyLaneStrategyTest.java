package ca.ulaval.glo4002.consulate.domain.dimensions.lanes.strategy;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.consulate.domain.Piece;
import ca.ulaval.glo4002.consulate.domain.Species;
import ca.ulaval.glo4002.consulate.domain.dimensions.HomeDimension;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.EntryRules;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.FeeUnit;
import ca.ulaval.glo4002.consulate.domain.files.PassageFile;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ConvoyLaneStrategyTest {

    private static final Piece A_CROSSING_FEE = new Piece(new BigDecimal("100.00"));
    private static final Piece A_FEE_PER_UNIT = new Piece(new BigDecimal("5.56"));
    private static final int A_MASS_KG = 120;
    private static final int NO_QUOTA = 0;
    private static final int AN_EVEN_CONVOY_QUOTA = 4;
    private static final int ITS_DEPARTURE_THRESHOLD = 2;
    private static final int AN_ODD_CONVOY_QUOTA = 5;

    private final ConvoyLaneStrategy strategy = new ConvoyLaneStrategy();
    private final PassageFile firstFile = createFile("EX-01");
    private final PassageFile secondFile = createFile("EX-02");
    private final PassageFile thirdFile = createFile("EX-03");

    @Test
    void givenConvoyBelowItsDepartureThreshold_whenSelectingBoardedFiles_thenNobodyBoards() {
        List<PassageFile> boardedFiles = strategy.selectBoardedFiles(
                List.of(firstFile), rulesWithQuota(AN_EVEN_CONVOY_QUOTA));

        assertEquals(List.of(), boardedFiles);
    }

    @Test
    void givenConvoyReachingItsDepartureThreshold_whenSelectingBoardedFiles_thenConvoyDeparts() {
        List<PassageFile> boardedFiles = strategy.selectBoardedFiles(
                List.of(firstFile, secondFile), rulesWithQuota(AN_EVEN_CONVOY_QUOTA));

        assertEquals(List.of(firstFile, secondFile), boardedFiles);
    }

    @Test
    void givenOddConvoyQuotaAndCandidatesJustBelowHalf_whenSelectingBoardedFiles_thenNobodyBoards() {
        List<PassageFile> boardedFiles = strategy.selectBoardedFiles(
                List.of(firstFile, secondFile), rulesWithQuota(AN_ODD_CONVOY_QUOTA));

        assertEquals(List.of(), boardedFiles);
    }

    @Test
    void givenMoreFilesThanConvoyQuota_whenSelectingBoardedFiles_thenSelectsFirstFilesUpToQuota() {
        List<PassageFile> boardedFiles = strategy.selectBoardedFiles(
                List.of(firstFile, secondFile, thirdFile), rulesWithQuota(ITS_DEPARTURE_THRESHOLD));

        assertEquals(List.of(firstFile, secondFile), boardedFiles);
    }

    @Test
    void givenConvoyWithoutQuota_whenSelectingBoardedFiles_thenNobodyBoards() {
        List<PassageFile> boardedFiles = strategy.selectBoardedFiles(List.of(firstFile), rulesWithQuota(NO_QUOTA));

        assertEquals(List.of(), boardedFiles);
    }

    @Test
    void givenConvoyBoardedFiles_whenCalculatingQuotaUsed_thenCountsTravellers() {
        assertEquals(2, strategy.calculateQuotaUsed(List.of(firstFile, secondFile)));
    }

    @Test
    void givenConvoy_whenCalculatingPayment_thenEachTravellerPaysTheFeePerUnit() {
        assertEquals(A_FEE_PER_UNIT, strategy.calculatePayment(firstFile, A_FEE_PER_UNIT));
    }

    @Test
    void givenConvoy_whenGettingFeeUnit_thenIsPerTraveller() {
        assertEquals(FeeUnit.PER_TRAVELLER, strategy.getFeeUnit());
    }

    private EntryRules rulesWithQuota(int entryQuota) {
        return new EntryRules(entryQuota, A_CROSSING_FEE);
    }

    private PassageFile createFile(String existenceNumber) {
        return new PassageFile(existenceNumber, 1, HomeDimension.SALARIA, A_MASS_KG, Species.QUIDAM, 1);
    }
}
