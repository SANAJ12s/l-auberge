package ca.ulaval.glo4002.consulate.domain.hearing;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.consulate.domain.Species;
import ca.ulaval.glo4002.consulate.domain.dimensions.HomeDimension;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.EntryRules;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneEntryType;
import ca.ulaval.glo4002.consulate.domain.files.FileStatus;
import ca.ulaval.glo4002.consulate.domain.files.PassageFile;

import static org.junit.jupiter.api.Assertions.*;

class DimensionCrossingTest {

    private static final HomeDimension A_DIMENSION = HomeDimension.SALARIA;
    private static final LaneEntryType A_LANE = LaneEntryType.PORTAL;
    private static final int A_HEARING_NUMBER = 4;
    private static final int AN_ENTRY_QUOTA = 4;
    private static final BigDecimal A_CROSSING_FEE = new BigDecimal("100.00");
    private static final Species A_SPECIES = Species.QUIDAM;
    private static final LaneEntryType CURRENT_LANE = LaneEntryType.CURRENT;
    private static final Species CURRENT_SPECIES = Species.ONDIN;
    private static final int CONVOY_CAPACITY = 4;
    private static final int CONVOY_MINIMUM_TRAVELLERS = 2;
    private static final int A_TRAVELLER_MASS_KG = 75;

    private static final String FIRST_EXISTENCE_NUMBER = "EX-01";
    private static final String SECOND_EXISTENCE_NUMBER = "EX-02";

    private static final String FIRST_CURRENT_TRAVELLER = "EX-01";
    private static final String SECOND_CURRENT_TRAVELLER = "EX-02";

    private static final int FIRST_CURRENT_MASS_KG = 100;
    private static final int SECOND_CURRENT_MASS_KG = 80;

    private static final int CURRENT_ENTRY_QUOTA = 200;
    private static final int EXPECTED_CURRENT_QUOTA_USED = 180;
    private static final int EXPECTED_CURRENT_QUOTA_LOST = 20;

    private static final BigDecimal CURRENT_CROSSING_FEE = new BigDecimal("1000.00");
    private static final BigDecimal EXPECTED_CURRENT_FEE_PER_UNIT = new BigDecimal("5.56");
    private static final BigDecimal EXPECTED_CURRENT_COLLECTED = new BigDecimal("1000.80");

    private static final BigDecimal EXPECTED_CONVOY_FEE_PER_TRAVELLER = new BigDecimal("50.00");

    private static final String WAITING_CURRENT_TRAVELLER = "EX-03";
    private static final int HEAVY_CURRENT_MASS_KG = 120;
    private static final int TOO_HEAVY_CURRENT_MASS_KG = 90;
    private static final int LIGHT_CURRENT_MASS_KG = 60;
    private static final BigDecimal EXPECTED_HEAVY_CURRENT_PAYMENT = new BigDecimal("667.20");
    private static final BigDecimal EXPECTED_LIGHT_CURRENT_PAYMENT = new BigDecimal("333.60");

    private static final int NO_QUOTA = 0;
    private static final BigDecimal NO_CROSSING_FEE = new BigDecimal("0.00");
    private static final BigDecimal EXPECTED_HALF_OF_CROSSING_FEE = new BigDecimal("50.00");

    @Test
    void givenNoTravellerReady_whenExecutingCrossing_thenReportsUnusedQuotaAndNoCollectedFee() {
        DimensionCrossing crossing = createCrossing(AN_ENTRY_QUOTA, A_CROSSING_FEE);

        CrossingReport report = crossing.execute(List.of(), A_HEARING_NUMBER);

        assertAll(
                () -> assertEquals(A_DIMENSION, report.dimension()),
                () -> assertEquals(AN_ENTRY_QUOTA, report.entryQuota()),
                () -> assertEquals(0, report.quotaUsed()),
                () -> assertEquals(AN_ENTRY_QUOTA, report.quotaLost()),
                () -> assertEquals(List.of(), report.boardedTravellers()),
                () -> assertNull(report.feePerUnit()),
                () -> assertNull(report.collected()));
    }

    @Test
    void givenMoreTravellersThanQuota_whenExecutingCrossing_thenBoardsOnlyUpToQuota() {
        PassageFile firstFile = createReadyFile("EX-01");
        PassageFile secondFile = createReadyFile("EX-02");
        PassageFile travellerOverQuota = createReadyFile("EX-03");
        DimensionCrossing crossing = createCrossing(2, A_CROSSING_FEE);

        CrossingReport report = crossing.execute(
                List.of(firstFile, secondFile, travellerOverQuota),
                A_HEARING_NUMBER);

        assertAll(
                () -> assertEquals(List.of("EX-01", "EX-02"), report.boardedTravellers()),
                () -> assertEquals(FileStatus.CLOSED, firstFile.getStatus()),
                () -> assertEquals(FileStatus.CLOSED, secondFile.getStatus()),
                () -> assertEquals(FileStatus.TO_BOARD, travellerOverQuota.getStatus()),
                () -> assertEquals(EXPECTED_HALF_OF_CROSSING_FEE, report.feePerUnit()),
                () -> assertEquals(A_CROSSING_FEE, report.collected()),
                () -> assertNull(travellerOverQuota.getFeePaid()),
                () -> assertNull(travellerOverQuota.getBoardedAtHearing()));
    }

    @Test
    void givenThreeBoardedTravellers_whenExecutingCrossing_thenRoundsEachFeeAndCollectsPaidAmounts() {
        List<PassageFile> readyFiles = List.of(
                createReadyFile("EX-01"),
                createReadyFile("EX-02"),
                createReadyFile("EX-03"));
        DimensionCrossing crossing = createCrossing(AN_ENTRY_QUOTA, A_CROSSING_FEE);

        CrossingReport report = crossing.execute(readyFiles, A_HEARING_NUMBER);

        assertAll(
                () -> assertEquals(new BigDecimal("33.33"), report.feePerUnit()),
                () -> assertEquals(new BigDecimal("99.99"), report.collected()),
                () -> readyFiles.forEach(file -> assertEquals(new BigDecimal("33.33"), file.getFeePaid())),
                () -> readyFiles.forEach(file -> assertEquals(A_HEARING_NUMBER, file.getBoardedAtHearing())));
    }

    @Test
    void whenFeeIsExactlyBetweenTwoCents_thenRoundsToNearestEvenCent() {
        List<PassageFile> readyFiles = List.of(
                createReadyFile("EX-01"),
                createReadyFile("EX-02"));
        DimensionCrossing crossing = createCrossing(AN_ENTRY_QUOTA, new BigDecimal("10.01"));

        CrossingReport report = crossing.execute(readyFiles, A_HEARING_NUMBER);

        assertAll(
                () -> assertEquals(new BigDecimal("5.00"), report.feePerUnit()),
                () -> assertEquals(new BigDecimal("10.00"), report.collected()));
    }

    @Test
    void givenCurrentLane_whenExecutingCrossing_thenQuotaIsCalculatedInKilograms() {
        PassageFile firstFile = createCurrentReadyFile(FIRST_CURRENT_TRAVELLER, FIRST_CURRENT_MASS_KG);
        PassageFile secondFile = createCurrentReadyFile(SECOND_CURRENT_TRAVELLER, SECOND_CURRENT_MASS_KG);
        DimensionCrossing crossing = new DimensionCrossing(A_DIMENSION, CURRENT_LANE,
                new EntryRules(CURRENT_ENTRY_QUOTA, CURRENT_CROSSING_FEE));
        CrossingReport report = crossing.execute(List.of(firstFile, secondFile), A_HEARING_NUMBER);

        assertAll(
                () -> assertEquals(A_DIMENSION, report.dimension()),
                () -> assertEquals(CURRENT_LANE, report.lane()),
                () -> assertEquals(CURRENT_ENTRY_QUOTA, report.entryQuota()),
                () -> assertEquals(EXPECTED_CURRENT_QUOTA_USED, report.quotaUsed()),
                () -> assertEquals(EXPECTED_CURRENT_QUOTA_LOST, report.quotaLost()),
                () -> assertEquals(List.of(FIRST_CURRENT_TRAVELLER, SECOND_CURRENT_TRAVELLER),
                        report.boardedTravellers()),
                () -> assertEquals(CURRENT_CROSSING_FEE, report.crossingFee()),
                () -> assertEquals(FeeUnit.PER_KG, report.feeUnit()),
                () -> assertEquals(EXPECTED_CURRENT_FEE_PER_UNIT, report.feePerUnit()),
                () -> assertEquals(EXPECTED_CURRENT_COLLECTED, report.collected()));
    }

    @Test
    void givenNotEnoughTravellersForConvoy_whenExecutingCrossing_thenNobodyBoards() {
        PassageFile firstFile = createConvoyReadyFile(FIRST_EXISTENCE_NUMBER);

        DimensionCrossing crossing = new DimensionCrossing(
                A_DIMENSION,
                LaneEntryType.CONVOY,
                new EntryRules(CONVOY_CAPACITY, A_CROSSING_FEE));

        CrossingReport report = crossing.execute(
                List.of(firstFile),
                A_HEARING_NUMBER);

        assertAll(
                () -> assertEquals(List.of(), report.boardedTravellers()),
                () -> assertEquals(0, report.quotaUsed()),
                () -> assertEquals(CONVOY_CAPACITY, report.quotaLost()),
                () -> assertNull(report.feePerUnit()),
                () -> assertNull(report.collected()),
                () -> assertNull(firstFile.getFeePaid()),
                () -> assertEquals(
                        FileStatus.TO_BOARD,
                        firstFile.getStatus()));
    }

    @Test
    void givenEnoughTravellersForConvoy_whenExecutingCrossing_thenConvoyDeparts() {
        PassageFile firstFile = createConvoyReadyFile(FIRST_EXISTENCE_NUMBER);
        PassageFile secondFile = createConvoyReadyFile(SECOND_EXISTENCE_NUMBER);
        DimensionCrossing crossing = new DimensionCrossing(A_DIMENSION, LaneEntryType.CONVOY,
                new EntryRules(CONVOY_CAPACITY, A_CROSSING_FEE));
        CrossingReport report = crossing.execute(
                List.of(firstFile, secondFile), A_HEARING_NUMBER);

        assertAll(
                () -> assertEquals(List.of(FIRST_EXISTENCE_NUMBER, SECOND_EXISTENCE_NUMBER),
                        report.boardedTravellers()),
                () -> assertEquals(CONVOY_MINIMUM_TRAVELLERS, report.quotaUsed()),
                () -> assertEquals(CONVOY_CAPACITY - CONVOY_MINIMUM_TRAVELLERS, report.quotaLost()),
                () -> assertEquals(FeeUnit.PER_TRAVELLER, report.feeUnit()),
                () -> assertEquals(EXPECTED_CONVOY_FEE_PER_TRAVELLER, report.feePerUnit()),
                () -> assertEquals(A_CROSSING_FEE, report.collected()),
                () -> assertEquals(EXPECTED_CONVOY_FEE_PER_TRAVELLER, firstFile.getFeePaid()),
                () -> assertEquals(EXPECTED_CONVOY_FEE_PER_TRAVELLER, secondFile.getFeePaid()));
    }

    @Test
    void givenCurrentCandidateHeavierThanRemainingQuota_whenExecutingCrossing_thenBoardsLighterCandidateAfterIt() {
        PassageFile heavyFile = createCurrentReadyFile(FIRST_CURRENT_TRAVELLER, HEAVY_CURRENT_MASS_KG);
        PassageFile tooHeavyFile = createCurrentReadyFile(WAITING_CURRENT_TRAVELLER, TOO_HEAVY_CURRENT_MASS_KG);
        PassageFile lightFile = createCurrentReadyFile(SECOND_CURRENT_TRAVELLER, LIGHT_CURRENT_MASS_KG);

        CrossingReport report = executeCurrentCrossing(List.of(heavyFile, tooHeavyFile, lightFile));

        assertAll(
                () -> assertEquals(List.of(FIRST_CURRENT_TRAVELLER, SECOND_CURRENT_TRAVELLER),
                        report.boardedTravellers()),
                () -> assertEquals(EXPECTED_CURRENT_QUOTA_USED, report.quotaUsed()),
                () -> assertEquals(EXPECTED_CURRENT_QUOTA_LOST, report.quotaLost()));
    }

    @Test
    void givenCurrentCandidateHeavierThanRemainingQuota_whenExecutingCrossing_thenOnlyBoardedMassSharesTheFee() {
        PassageFile heavyFile = createCurrentReadyFile(FIRST_CURRENT_TRAVELLER, HEAVY_CURRENT_MASS_KG);
        PassageFile tooHeavyFile = createCurrentReadyFile(WAITING_CURRENT_TRAVELLER, TOO_HEAVY_CURRENT_MASS_KG);
        PassageFile lightFile = createCurrentReadyFile(SECOND_CURRENT_TRAVELLER, LIGHT_CURRENT_MASS_KG);

        CrossingReport report = executeCurrentCrossing(List.of(heavyFile, tooHeavyFile, lightFile));

        assertAll(
                () -> assertEquals(EXPECTED_CURRENT_FEE_PER_UNIT, report.feePerUnit()),
                () -> assertEquals(EXPECTED_HEAVY_CURRENT_PAYMENT, heavyFile.getFeePaid()),
                () -> assertEquals(EXPECTED_LIGHT_CURRENT_PAYMENT, lightFile.getFeePaid()),
                () -> assertEquals(EXPECTED_CURRENT_COLLECTED, report.collected()));
    }

    @Test
    void givenCurrentCandidateHeavierThanRemainingQuota_whenExecutingCrossing_thenSkippedCandidateWaitsUnpaid() {
        PassageFile heavyFile = createCurrentReadyFile(FIRST_CURRENT_TRAVELLER, HEAVY_CURRENT_MASS_KG);
        PassageFile tooHeavyFile = createCurrentReadyFile(WAITING_CURRENT_TRAVELLER, TOO_HEAVY_CURRENT_MASS_KG);
        PassageFile lightFile = createCurrentReadyFile(SECOND_CURRENT_TRAVELLER, LIGHT_CURRENT_MASS_KG);

        executeCurrentCrossing(List.of(heavyFile, tooHeavyFile, lightFile));

        assertAll(
                () -> assertEquals(FileStatus.TO_BOARD, tooHeavyFile.getStatus()),
                () -> assertNull(tooHeavyFile.getFeePaid()),
                () -> assertNull(tooHeavyFile.getBoardedAtHearing()));
    }

    @Test
    void givenPortalWithoutQuota_whenExecutingCrossing_thenNobodyBoardsOrPays() {
        PassageFile file = createReadyFile(FIRST_EXISTENCE_NUMBER);
        DimensionCrossing crossing = createCrossing(NO_QUOTA, A_CROSSING_FEE);

        CrossingReport report = crossing.execute(List.of(file), A_HEARING_NUMBER);

        assertNobodyBoardedWithoutQuota(report, file);
    }

    @Test
    void givenCurrentWithoutQuota_whenExecutingCrossing_thenNobodyBoardsOrPays() {
        PassageFile file = createCurrentReadyFile(FIRST_CURRENT_TRAVELLER, FIRST_CURRENT_MASS_KG);
        DimensionCrossing crossing = new DimensionCrossing(A_DIMENSION, CURRENT_LANE,
                new EntryRules(NO_QUOTA, CURRENT_CROSSING_FEE));

        CrossingReport report = crossing.execute(List.of(file), A_HEARING_NUMBER);

        assertNobodyBoardedWithoutQuota(report, file);
    }

    @Test
    void givenConvoyWithoutQuota_whenExecutingCrossing_thenNobodyBoardsOrPays() {
        PassageFile file = createConvoyReadyFile(FIRST_EXISTENCE_NUMBER);
        DimensionCrossing crossing = new DimensionCrossing(A_DIMENSION, LaneEntryType.CONVOY,
                new EntryRules(NO_QUOTA, A_CROSSING_FEE));

        CrossingReport report = crossing.execute(List.of(file), A_HEARING_NUMBER);

        assertNobodyBoardedWithoutQuota(report, file);
    }

    @Test
    void givenFreePortalWithBoardedTravellers_whenExecutingCrossing_thenFeeAndCollectedAreZero() {
        PassageFile firstFile = createReadyFile(FIRST_EXISTENCE_NUMBER);
        PassageFile secondFile = createReadyFile(SECOND_EXISTENCE_NUMBER);
        DimensionCrossing crossing = createCrossing(AN_ENTRY_QUOTA, NO_CROSSING_FEE);

        CrossingReport report = crossing.execute(List.of(firstFile, secondFile), A_HEARING_NUMBER);

        assertAll(
                () -> assertEquals(NO_CROSSING_FEE, report.feePerUnit()),
                () -> assertEquals(NO_CROSSING_FEE, report.collected()),
                () -> assertEquals(NO_CROSSING_FEE, firstFile.getFeePaid()),
                () -> assertEquals(NO_CROSSING_FEE, secondFile.getFeePaid()));
    }

    @Test
    void givenFreeCurrentWithBoardedTravellers_whenExecutingCrossing_thenFeeAndCollectedAreZero() {
        PassageFile file = createCurrentReadyFile(FIRST_CURRENT_TRAVELLER, FIRST_CURRENT_MASS_KG);
        DimensionCrossing crossing = new DimensionCrossing(A_DIMENSION, CURRENT_LANE,
                new EntryRules(CURRENT_ENTRY_QUOTA, NO_CROSSING_FEE));

        CrossingReport report = crossing.execute(List.of(file), A_HEARING_NUMBER);

        assertAll(
                () -> assertEquals(FeeUnit.PER_KG, report.feeUnit()),
                () -> assertEquals(0, BigDecimal.ZERO.compareTo(report.feePerUnit())),
                () -> assertEquals(0, BigDecimal.ZERO.compareTo(report.collected())),
                () -> assertEquals(0, BigDecimal.ZERO.compareTo(file.getFeePaid())));
    }

    private void assertNobodyBoardedWithoutQuota(CrossingReport report, PassageFile file) {
        assertAll(
                () -> assertEquals(List.of(), report.boardedTravellers()),
                () -> assertEquals(0, report.quotaUsed()),
                () -> assertEquals(0, report.quotaLost()),
                () -> assertNull(report.feePerUnit()),
                () -> assertNull(report.collected()),
                () -> assertEquals(FileStatus.TO_BOARD, file.getStatus()),
                () -> assertNull(file.getFeePaid()));
    }

    private DimensionCrossing createCrossing(int quota, BigDecimal crossingFee) {
        return new DimensionCrossing(A_DIMENSION, A_LANE, new EntryRules(quota, crossingFee));
    }

    private CrossingReport executeCurrentCrossing(List<PassageFile> candidates) {
        DimensionCrossing crossing = new DimensionCrossing(A_DIMENSION, CURRENT_LANE,
                new EntryRules(CURRENT_ENTRY_QUOTA, CURRENT_CROSSING_FEE));
        return crossing.execute(candidates, A_HEARING_NUMBER);
    }

    private PassageFile createReadyFile(String existenceNumber) {
        PassageFile file = new PassageFile(existenceNumber, 1, HomeDimension.SALARIA, 75, A_SPECIES, 1);
        file.changeStatus(FileStatus.TO_BOARD);
        return file;
    }

    private PassageFile createCurrentReadyFile(String existenceNumber, int massKg) {
        PassageFile file = new PassageFile(existenceNumber, 1, A_DIMENSION, massKg, CURRENT_SPECIES, 1);
        file.changeStatus(FileStatus.TO_BOARD);
        return file;
    }

    private PassageFile createConvoyReadyFile(String existenceNumber) {
        PassageFile file = new PassageFile(existenceNumber, 1, A_DIMENSION, A_TRAVELLER_MASS_KG, Species.MENHIR, 1);
        file.changeStatus(FileStatus.TO_BOARD);

        return file;
    }
}
