package ca.ulaval.glo4002.consulate.domain;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.consulate.domain.dimensions.DimensionEntryRules;
import ca.ulaval.glo4002.consulate.domain.dimensions.HomeDimension;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.EntryRules;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.FeeUnit;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.Lane;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneEntryType;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneStation;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneStatus;
import ca.ulaval.glo4002.consulate.domain.files.FileStatus;
import ca.ulaval.glo4002.consulate.domain.files.PassageFile;
import ca.ulaval.glo4002.consulate.domain.files.PassageFileArchive;
import ca.ulaval.glo4002.consulate.domain.hearing.CrossingReport;
import ca.ulaval.glo4002.consulate.domain.hearing.HearingReport;
import ca.ulaval.glo4002.consulate.domain.species.*;

import static org.assertj.core.api.Assertions.assertThat;

public abstract class ConsulateRepositoryTest {

    private static final int A_NIGHT = 1;
    private static final int A_LATER_NIGHT = 2;
    private static final int A_HEARING = 1;
    private static final HomeDimension A_DIMENSION = HomeDimension.SALARIA;
    private static final int AN_ENTRY_QUOTA = 2;
    private static final Piece A_CROSSING_FEE = new Piece(new BigDecimal("12.50"));
    private static final int A_MASS_KG = 70;
    private static final String A_TRAVELLER = "EX-4417-Q";
    private static final String ANOTHER_TRAVELLER = "EX-1234-A";
    private static final int AN_UNSAVED_NIGHT = 9;

    private ConsulateRepository repository;

    protected abstract ConsulateRepository createConsulateRepository();

    protected abstract ConsulateRepository reopenConsulateRepository();

    @BeforeEach
    void setUp() {
        repository = createConsulateRepository();
    }

    @Test
    void givenASavedConsulate_whenTheRepositoryIsReopened_thenTheSavedConsulateStateIsRestored() {
        Consulate savedConsulate = aLoadedConsulate();
        repository.save(savedConsulate);

        Consulate restoredConsulate = reopenConsulateRepository().getConsulate();

        assertThat(restoredConsulate).usingRecursiveComparison()
                .withStrictTypeChecking()
                .isEqualTo(savedConsulate);
    }

    @Test
    void givenASavedConsulate_whenModifyingTheObtainedConsulateWithoutSaving_thenTheModificationIsNotVisible() {
        repository.save(aLoadedConsulate());
        Consulate obtainedConsulate = repository.getConsulate();

        obtainedConsulate.addNightLog(new NightLog(AN_UNSAVED_NIGHT, new FactArchive()));

        assertThat(repository.getConsulate().getStatus().lastReceivedNight()).isEqualTo(A_LATER_NIGHT);
    }

    private Consulate aLoadedConsulate() {
        return new Consulate(aNightLogArchive(), aPassageFileArchive(), someDimensionEntryRules(),
                new ConsulateStatus(A_HEARING, A_LATER_NIGHT, A_NIGHT), aHearingReport());
    }

    private NightLogArchive aNightLogArchive() {
        return new NightLogArchive(List.of(
                new NightLog(A_NIGHT, factsOf(
                        new ArrivalFact(A_TRAVELLER, A_DIMENSION, A_MASS_KG, new Quidam()),
                        new ArrivalFact(ANOTHER_TRAVELLER, A_DIMENSION, A_MASS_KG, new Menhir()))),
                new NightLog(A_LATER_NIGHT, factsOf(
                        new ArrivalFact("EX-9999-Z", HomeDimension.NIMBE, A_MASS_KG, new Merfolk()),
                        new DepartureFact(ANOTHER_TRAVELLER)))));
    }

    private PassageFileArchive aPassageFileArchive() {
        return new PassageFileArchive(List.of(
                new PassageFile(A_TRAVELLER, 1, A_DIMENSION, A_MASS_KG,
                        new Quidam(), A_HEARING,
                        FileStatus.CLOSED, A_HEARING, A_CROSSING_FEE),

                new PassageFile(A_TRAVELLER, 2, A_DIMENSION, A_MASS_KG,
                        new Quidam(), A_HEARING),

                new PassageFile(ANOTHER_TRAVELLER, 1, A_DIMENSION, A_MASS_KG,
                        new Menhir(), A_HEARING,
                        FileStatus.TO_BOARD, null, null)));
    }

    private DimensionEntryRules someDimensionEntryRules() {
        return new DimensionEntryRules(
                Map.of(A_DIMENSION, new LaneStation(List.of(
                        new Lane(LaneEntryType.PORTAL, LaneStatus.SERVED,
                                new EntryRules(AN_ENTRY_QUOTA, A_CROSSING_FEE), 1),
                        new Lane(LaneEntryType.CONVOY, LaneStatus.CLOSED, EntryRules.closed(), 0)))),
                Map.of(HomeDimension.BOUCANIA, new LaneStation(List.of(
                        new Lane(LaneEntryType.CURRENT, new EntryRules(5, new Piece(new BigDecimal("7.20"))))))));
    }

    private HearingReport aHearingReport() {
        return new HearingReport(A_HEARING, List.of(A_NIGHT), List.of(
                new CrossingReport(A_DIMENSION, LaneEntryType.PORTAL, AN_ENTRY_QUOTA, 1, 1, List.of(A_TRAVELLER),
                        A_CROSSING_FEE, FeeUnit.PER_TRAVELLER, A_CROSSING_FEE, A_CROSSING_FEE)));
    }

    private FactArchive factsOf(Fact... facts) {
        FactArchive factArchive = new FactArchive();
        for (Fact fact : facts) {
            factArchive.addFact(fact);
        }
        return factArchive;
    }
}
