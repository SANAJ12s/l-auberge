package ca.ulaval.glo4002.consulate.domain;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.consulate.domain.dimensions.HomeDimension;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.EntryRules;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.Lane;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneEntryType;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneStation;
import ca.ulaval.glo4002.consulate.domain.files.FileStatus;
import ca.ulaval.glo4002.consulate.domain.species.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ConsulateTest {

    private static final int A_RECEIVED_NIGHT = 7;
    private static final int AN_EARLIER_NIGHT = 4;
    private static final NightLog A_RECEIVED_NIGHT_LOG = new NightLog(A_RECEIVED_NIGHT, new FactArchive());
    private static final NightLog ANOTHER_LOG_OF_THE_RECEIVED_NIGHT = new NightLog(A_RECEIVED_NIGHT, new FactArchive());
    private static final NightLog AN_EARLIER_NIGHT_LOG = new NightLog(AN_EARLIER_NIGHT, new FactArchive());
    private static final Passage A_HEAVY_HYLEE_PASSAGE = new Passage("T1", HomeDimension.HYLEE, 120, new Merfolk());
    private static final Passage A_MEDIUM_HYLEE_PASSAGE = new Passage("T2", HomeDimension.HYLEE, 90,
            new Plantagenet());
    private static final Passage A_LIGHT_HYLEE_PASSAGE = new Passage("T3", HomeDimension.HYLEE, 60, new Merfolk());
    private static final Passage A_FIRST_TESSELLE_PASSAGE = new Passage("M1", HomeDimension.TESSELLE, 500,
            new Menhir());
    private static final Passage A_SECOND_TESSELLE_PASSAGE = new Passage("M2", HomeDimension.TESSELLE, 500,
            new Menhir());
    private static final Passage A_THIRD_TESSELLE_PASSAGE = new Passage("M3", HomeDimension.TESSELLE, 500,
            new Menhir());
    private static final Passage A_FIRST_SALARIA_PASSAGE = new Passage("Q1", HomeDimension.SALARIA, 70, new Quidam());
    private static final Passage A_SECOND_SALARIA_PASSAGE = new Passage("Q2", HomeDimension.SALARIA, 80,
            new Quidam());
    private static final Passage A_FIRST_NIMBE_PASSAGE = new Passage("Q1", HomeDimension.NIMBE, 70, new Quidam());
    private static final Passage A_SECOND_NIMBE_PASSAGE = new Passage("Q2", HomeDimension.NIMBE, 80, new Quidam());

    private Consulate consulate;

    @BeforeEach
    void setUp() {
        consulate = new Consulate();
    }

    @Test
    void givenAReceivedNight_whenAddingAnEarlierNightLog_thenThrowsNightOutOfOrder() {
        consulate.addNightLog(A_RECEIVED_NIGHT_LOG);

        assertThrows(NightOutOfOrderException.class, () -> consulate.addNightLog(AN_EARLIER_NIGHT_LOG));
    }

    @Test
    void givenAReceivedNight_whenAddingTheSameNightLog_thenThrowsNightOutOfOrder() {
        consulate.addNightLog(A_RECEIVED_NIGHT_LOG);

        assertThrows(NightOutOfOrderException.class, () -> consulate.addNightLog(ANOTHER_LOG_OF_THE_RECEIVED_NIGHT));
    }

    @Test
    void givenAReceivedNight_whenAddingAnEarlierNightLog_thenLastReceivedNightIsUnchanged() {
        consulate.addNightLog(A_RECEIVED_NIGHT_LOG);

        assertThrows(NightOutOfOrderException.class, () -> consulate.addNightLog(AN_EARLIER_NIGHT_LOG));

        assertEquals(A_RECEIVED_NIGHT, consulate.getStatus().lastReceivedNight());
    }

    @Test
    void givenACurrentLaneThatPassesOverAHeavyTraveller_whenHearing_thenWaitingTravellersCountsOnlyThePassedOverOne() {
        openLane(HomeDimension.HYLEE, LaneEntryType.CURRENT, 200);
        receivePassages(A_HEAVY_HYLEE_PASSAGE, A_MEDIUM_HYLEE_PASSAGE, A_LIGHT_HYLEE_PASSAGE);

        consulate.executeHearing();

        assertEquals(1, waitingTravellers(HomeDimension.HYLEE, LaneEntryType.CURRENT));
    }

    @Test
    void givenAConvoyBelowItsDepartureThreshold_whenHearing_thenWaitingTravellersCountsEveryCandidate() {
        openLane(HomeDimension.TESSELLE, LaneEntryType.CONVOY, 10);
        receivePassages(A_FIRST_TESSELLE_PASSAGE, A_SECOND_TESSELLE_PASSAGE, A_THIRD_TESSELLE_PASSAGE);

        consulate.executeHearing();

        assertEquals(3, waitingTravellers(HomeDimension.TESSELLE, LaneEntryType.CONVOY));
    }

    @Test
    void givenEveryoneBoards_whenHearing_thenNobodyIsWaiting() {
        openLane(HomeDimension.SALARIA, LaneEntryType.PORTAL, 4);
        receivePassages(A_FIRST_SALARIA_PASSAGE, A_SECOND_SALARIA_PASSAGE);

        consulate.executeHearing();

        assertEquals(0, waitingTravellers(HomeDimension.SALARIA, LaneEntryType.PORTAL));
    }

    @Test
    void givenALaneThatNeverOpened_whenHearing_thenWaitingTravellersCountsTheFilesToBoard() {
        receivePassages(A_FIRST_NIMBE_PASSAGE, A_SECOND_NIMBE_PASSAGE);

        consulate.executeHearing();

        assertEquals(2, waitingTravellers(HomeDimension.NIMBE, LaneEntryType.PORTAL));
    }

    @Test
    void givenAConsulateWithState_whenCopying_thenCopyHasTheSameState() {
        openLane(HomeDimension.SALARIA, LaneEntryType.PORTAL, 1);
        receivePassages(A_FIRST_SALARIA_PASSAGE, A_SECOND_SALARIA_PASSAGE);
        consulate.executeHearing();

        Consulate copy = consulate.copy();

        assertThat(copy).usingRecursiveComparison().isEqualTo(consulate);
    }

    @Test
    void givenACopy_whenTheCopyBoardsAWaitingTraveller_thenTheOriginalFileIsStillToBoard() {
        openLane(HomeDimension.SALARIA, LaneEntryType.PORTAL, 1);
        receivePassages(A_FIRST_SALARIA_PASSAGE, A_SECOND_SALARIA_PASSAGE);
        consulate.executeHearing();
        Consulate copy = consulate.copy();

        copy.executeHearing();

        assertEquals(FileStatus.TO_BOARD,
                consulate.getCurrentPassageFile(A_SECOND_SALARIA_PASSAGE.existenceNumber()).getStatus());
    }

    private void openLane(HomeDimension dimension, LaneEntryType laneType, int quota) {
        Lane lane = new Lane(laneType, new EntryRules(quota, new Piece(new BigDecimal("1000.00"))));
        consulate.submitRules(dimension, new LaneStation(List.of(lane)));
    }

    private record Passage(String existenceNumber, HomeDimension dimension, int massKg, Species species) {
    }

    private void receivePassages(Passage... passages) {
        FactArchive factArchive = new FactArchive();
        for (Passage passage : passages) {
            factArchive.addFact(new ArrivalFact(passage.existenceNumber(), passage.dimension(), passage.massKg(),
                    passage.species()));
            factArchive.addFact(new DepartureFact(passage.existenceNumber()));
        }
        consulate.addNightLog(new NightLog(1, factArchive));
    }

    private int waitingTravellers(HomeDimension dimension, LaneEntryType laneType) {
        return consulate.getEffectiveRules()
                .get(dimension)
                .getLanes()
                .stream()
                .filter(lane -> lane.getLaneEntryType() == laneType)
                .findFirst()
                .orElseThrow()
                .getWaitingTravellers();
    }
}
