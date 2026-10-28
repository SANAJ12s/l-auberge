package ca.ulaval.glo4002.consulate.application;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import ca.ulaval.glo4002.consulate.domain.Consulate;
import ca.ulaval.glo4002.consulate.domain.ConsulateRepository;
import ca.ulaval.glo4002.consulate.domain.dimensions.HomeDimension;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.EntryRules;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.Lane;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneEntryType;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.Lanes;
import ca.ulaval.glo4002.consulate.infrastructure.sqlite.SQLiteConsulateRepository;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ConsulateServiceConcurrencyTest {

    private static final int SUBMISSIONS_PER_DIMENSION = 3;
    private static final List<HomeDimension> VALID_DIMENSIONS = List.of(
            HomeDimension.SALARIA,
            HomeDimension.BOUCANIA,
            HomeDimension.HYLEE,
            HomeDimension.NIMBE,
            HomeDimension.NOCTAMBULIE,
            HomeDimension.TESSELLE);

    @TempDir
    private Path temporaryDirectory;

    @Test
    void givenSharedService_whenSubmittingRulesConcurrently_thenEachReadModifySaveRunsAloneAndNoUpdateIsLost()
            throws Exception {
        RecordingRepository repository = new RecordingRepository(
                new SQLiteConsulateRepository(temporaryDirectory.resolve("consulate.db")));
        ConsulateService service = new ConsulateService(repository);
        CountDownLatch start = new CountDownLatch(1);
        ExecutorService executor = Executors.newFixedThreadPool(VALID_DIMENSIONS.size() * SUBMISSIONS_PER_DIMENSION);
        List<Future<?>> submissions = new ArrayList<>();

        try {
            for (HomeDimension dimension : VALID_DIMENSIONS) {
                for (int submission = 1; submission <= SUBMISSIONS_PER_DIMENSION; submission++) {
                    int quota = submission;
                    submissions.add(executor.submit(() -> {
                        start.await();
                        service.submitRules(dimension, portalRules(quota));
                        return null;
                    }));
                }
            }
            start.countDown();
            for (Future<?> submission : submissions) {
                submission.get();
            }
        } finally {
            executor.shutdownNow();
        }

        assertEquals(1, repository.maximumConcurrentOperations());
        assertEquals(VALID_DIMENSIONS.size(), repository.getConsulate().getPendingRules().size());
    }

    private Lanes portalRules(int quota) {
        Lanes lanes = new Lanes();
        lanes.updateLaneRules(List.of(new Lane(LaneEntryType.PORTAL, new EntryRules(quota, new BigDecimal("10.00")))));
        return lanes;
    }

    /**
     * Counts operations between getConsulate and save, slowing loads down to make
     * overlapping operations visible.
     */
    private static final class RecordingRepository implements ConsulateRepository {

        private static final long LOAD_DELAY_MILLIS = 10;

        private final ConsulateRepository delegate;
        private final AtomicInteger activeOperations = new AtomicInteger();
        private final AtomicInteger maximumActiveOperations = new AtomicInteger();

        private RecordingRepository(ConsulateRepository delegate) {
            this.delegate = delegate;
        }

        @Override
        public Consulate getConsulate() {
            maximumActiveOperations.accumulateAndGet(activeOperations.incrementAndGet(), Math::max);
            try {
                Thread.sleep(LOAD_DELAY_MILLIS);
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
            }
            return delegate.getConsulate();
        }

        @Override
        public void save(Consulate consulate) {
            delegate.save(consulate);
            activeOperations.decrementAndGet();
        }

        private int maximumConcurrentOperations() {
            return maximumActiveOperations.get();
        }
    }
}
