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

import static org.assertj.core.api.Assertions.assertThat;

public abstract class ConsulateRepositoryTest {

    private static final int A_NIGHT = 1;
    private static final int A_LATER_NIGHT = 2;
    private static final HomeDimension A_DIMENSION = HomeDimension.SALARIA;
    private static final int AN_ENTRY_QUOTA = 2;
    private static final Piece A_CROSSING_FEE = new Piece(new BigDecimal("12.50"));
    private static final int ANOTHER_ENTRY_QUOTA = 5;
    private static final Piece ANOTHER_CROSSING_FEE = new Piece(new BigDecimal("7.20"));
    private static final int A_MASS_KG = 70;
    private static final String A_TRAVELLER = "EX-4417-Q";
    private static final String ANOTHER_TRAVELLER = "EX-1234-A";
    private static final String A_LATE_TRAVELLER = "EX-9999-Z";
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

        assertThat(restoredConsulate).usingRecursiveComparison().isEqualTo(savedConsulate);
    }

    @Test
    void givenASavedConsulate_whenModifyingTheObtainedConsulateWithoutSaving_thenTheModificationIsNotVisible() {
        repository.save(aLoadedConsulate());
        Consulate obtainedConsulate = repository.getConsulate();

        obtainedConsulate.addNightLog(new NightLog(AN_UNSAVED_NIGHT, new FactArchive()));

        assertThat(repository.getConsulate().getStatus().lastReceivedNight()).isEqualTo(A_LATER_NIGHT);
    }

    private Consulate aLoadedConsulate() {
        Consulate consulate = new Consulate();
        consulate.submitRules(A_DIMENSION, lanesWith(AN_ENTRY_QUOTA, A_CROSSING_FEE));
        consulate.addNightLog(new NightLog(A_NIGHT, factsOf(
                new ArrivalFact(A_TRAVELLER, A_DIMENSION, A_MASS_KG, Species.QUIDAM),
                new ArrivalFact(ANOTHER_TRAVELLER, A_DIMENSION, A_MASS_KG, Species.MENHIR))));
        consulate.executeHearing();
        consulate.addNightLog(new NightLog(A_LATER_NIGHT, factsOf(
                new ArrivalFact(A_LATE_TRAVELLER, A_DIMENSION, A_MASS_KG, Species.MERFOLK),
                new DepartureFact(ANOTHER_TRAVELLER))));
        consulate.submitRules(A_DIMENSION, lanesWith(ANOTHER_ENTRY_QUOTA, ANOTHER_CROSSING_FEE));
        return consulate;
    }

    private LaneStation lanesWith(int entryQuota, Piece crossingFee) {
        return new LaneStation(List.of(new Lane(LaneEntryType.PORTAL, new EntryRules(entryQuota, crossingFee))));
    }

    private FactArchive factsOf(Fact... facts) {
        FactArchive nightFactArchive = new FactArchive();
        for (Fact fact : facts) {
            nightFactArchive.addFact(fact);
        }
        return nightFactArchive;
    }
}
