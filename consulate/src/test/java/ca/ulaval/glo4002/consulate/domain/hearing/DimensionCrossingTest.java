package ca.ulaval.glo4002.consulate.domain.hearing;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;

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
                () -> assertEquals(FileStatus.TO_BOARD, travellerOverQuota.getStatus()));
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

    private DimensionCrossing createCrossing(int quota, BigDecimal crossingFee) {
        return new DimensionCrossing(A_DIMENSION, A_LANE, new EntryRules(quota, crossingFee));
    }

    private PassageFile createReadyFile(String existenceNumber) {
        PassageFile file = new PassageFile(existenceNumber, 1, HomeDimension.SALARIA, 75, 1);
        file.changeStatus(FileStatus.TO_BOARD);
        return file;
    }
}
