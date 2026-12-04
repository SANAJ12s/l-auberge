package ca.ulaval.glo4002.consulate.domain.dimensions.lanes.strategy;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.consulate.domain.Piece;
import ca.ulaval.glo4002.consulate.domain.dimensions.HomeDimension;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.EntryRules;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.FeeUnit;
import ca.ulaval.glo4002.consulate.domain.files.PassageFile;
import ca.ulaval.glo4002.consulate.domain.species.SpeciesFactory;
import ca.ulaval.glo4002.consulate.domain.species.SpeciesType;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CurrentLaneStrategyTest {

    private static final Piece A_CROSSING_FEE = new Piece(new BigDecimal("100.00"));
    private static final Piece A_FEE_PER_UNIT = new Piece(new BigDecimal("5.56"));
    private static final int A_MASS_KG = 120;
    private static final int NO_QUOTA = 0;
    private static final int A_CURRENT_QUOTA = 200;
    private static final int HEAVY_MASS_KG = 120;
    private static final int TOO_HEAVY_MASS_KG = 90;
    private static final int LIGHT_MASS_KG = 60;

    private final SpeciesFactory speciesFactory = new SpeciesFactory();
    private final CurrentLaneStrategy strategy = new CurrentLaneStrategy();
    private final PassageFile firstFile = createFile("EX-01", A_MASS_KG);

    @Test
    void givenCurrentCandidateHeavierThanRemainingQuota_whenSelectingBoardedFiles_thenBoardsLighterCandidateAfterIt() {
        PassageFile heavyFile = createFile("EX-01", HEAVY_MASS_KG);
        PassageFile tooHeavyFile = createFile("EX-03", TOO_HEAVY_MASS_KG);
        PassageFile lightFile = createFile("EX-02", LIGHT_MASS_KG);

        List<PassageFile> boardedFiles = strategy.selectBoardedFiles(
                List.of(heavyFile, tooHeavyFile, lightFile), rulesWithQuota(A_CURRENT_QUOTA));

        assertEquals(List.of(heavyFile, lightFile), boardedFiles);
    }

    @Test
    void givenCurrentWithoutQuota_whenSelectingBoardedFiles_thenNobodyBoards() {
        List<PassageFile> boardedFiles = strategy.selectBoardedFiles(List.of(firstFile), rulesWithQuota(NO_QUOTA));

        assertEquals(List.of(), boardedFiles);
    }

    @Test
    void givenCurrentBoardedFiles_whenCalculatingQuotaUsed_thenSumsMasses() {
        PassageFile heavyFile = createFile("EX-01", HEAVY_MASS_KG);
        PassageFile lightFile = createFile("EX-02", LIGHT_MASS_KG);

        assertEquals(HEAVY_MASS_KG + LIGHT_MASS_KG, strategy.calculateQuotaUsed(List.of(heavyFile, lightFile)));
    }

    @Test
    void givenCurrent_whenCalculatingPayment_thenTravellerPaysFeePerUnitTimesMass() {
        assertEquals(new Piece(new BigDecimal("667.20")), strategy.calculatePayment(firstFile, A_FEE_PER_UNIT));
    }

    @Test
    void givenCurrent_whenGettingFeeUnit_thenIsPerKilogram() {
        assertEquals(FeeUnit.PER_KG, strategy.getFeeUnit());
    }

    private EntryRules rulesWithQuota(int entryQuota) {
        return new EntryRules(entryQuota, A_CROSSING_FEE);
    }

    private PassageFile createFile(String existenceNumber, int massKg) {
        return new PassageFile(
                existenceNumber,
                1,
                HomeDimension.SALARIA,
                massKg,
                new SpeciesFactory().createSpecies(SpeciesType.QUIDAM),
                1);
    }
}
