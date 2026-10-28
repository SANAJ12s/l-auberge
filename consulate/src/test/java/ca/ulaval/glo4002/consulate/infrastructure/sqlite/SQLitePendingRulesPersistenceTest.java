package ca.ulaval.glo4002.consulate.infrastructure.sqlite;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import ca.ulaval.glo4002.consulate.domain.Consulate;
import ca.ulaval.glo4002.consulate.domain.Facts;
import ca.ulaval.glo4002.consulate.domain.NightLog;
import ca.ulaval.glo4002.consulate.domain.dimensions.HomeDimension;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.Lane;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneEntryType;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneStatus;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.Lanes;

import static ca.ulaval.glo4002.consulate.infrastructure.sqlite.ConsulateTestFixtures.createConsulateWithOpenLanes;
import static ca.ulaval.glo4002.consulate.infrastructure.sqlite.ConsulateTestFixtures.describe;
import static ca.ulaval.glo4002.consulate.infrastructure.sqlite.ConsulateTestFixtures.lanes;
import static ca.ulaval.glo4002.consulate.infrastructure.sqlite.ConsulateTestFixtures.portal;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SQLitePendingRulesPersistenceTest {

    private static final String DATABASE_FILE_NAME = "consulate.db";
    private static final int FIRST_NIGHT = 1;

    @TempDir
    private Path temporaryDirectory;

    @Test
    void givenDatabaseFromBeforePendingSubmissions_whenHoldingNextHearing_thenOnlySubmittedLanesApply()
            throws SQLException {
        Consulate consulateWithoutRestart = createConsulateWithPortalAndEmptySubmissions();
        new SQLiteConsulateRepository(databasePath()).save(createConsulateWithPortalAndEmptySubmissions());
        rewritePendingRulesInFormatBeforePendingSubmissions();
        Consulate restoredConsulate = new SQLiteConsulateRepository(databasePath()).getConsulate();
        List<String> stateBeforeHearing = describe(restoredConsulate);

        consulateWithoutRestart.executeHearing();
        restoredConsulate.executeHearing();

        Lanes salaria = restoredConsulate.getEffectiveRules().get(HomeDimension.SALARIA);
        assertAll(
                () -> assertEquals(describe(createConsulateWithPortalAndEmptySubmissions()), stateBeforeHearing),
                () -> assertEquals(describe(consulateWithoutRestart), describe(restoredConsulate)),
                () -> assertEquals(3, salaria.get(LaneEntryType.PORTAL).getEntryRules().getEntryQuota()),
                () -> assertFalse(salaria.get(LaneEntryType.CURRENT).isOpen()),
                () -> assertFalse(salaria.get(LaneEntryType.CONVOY).isOpen()),
                () -> assertTrue(restoredConsulate.getEffectiveRules()
                        .get(HomeDimension.NIMBE)
                        .values()
                        .stream()
                        .noneMatch(Lane::isOpen)));
    }

    @Test
    void givenEmptySubmission_whenRestartingAndHoldingHearing_thenItSurvivesAndClosesAllLanes() {
        Consulate consulate = createConsulateWithOpenLanes();
        consulate.submitRules(HomeDimension.SALARIA, lanes());
        new SQLiteConsulateRepository(databasePath()).save(consulate);

        Consulate restoredConsulate = new SQLiteConsulateRepository(databasePath()).getConsulate();
        Map<HomeDimension, Lanes> pendingRules = restoredConsulate.getPendingRules();
        restoredConsulate.executeHearing();

        assertAll(
                () -> assertEquals(List.of(HomeDimension.SALARIA), List.copyOf(pendingRules.keySet())),
                () -> assertTrue(pendingRules.get(HomeDimension.SALARIA).isEmpty()),
                () -> assertTrue(restoredConsulate.getEffectiveRules()
                        .get(HomeDimension.SALARIA)
                        .values()
                        .stream()
                        .noneMatch(Lane::isOpen)),
                () -> assertTrue(restoredConsulate.getEffectiveRules()
                        .get(HomeDimension.NIMBE)
                        .get(LaneEntryType.PORTAL)
                        .isOpen()));
    }

    @Test
    void givenNoPendingSubmission_whenRestartingAndHoldingHearing_thenEffectiveRulesAreKept() {
        Consulate consulateWithoutRestart = createConsulateWithOpenLanes();
        new SQLiteConsulateRepository(databasePath()).save(createConsulateWithOpenLanes());

        Consulate restoredConsulate = new SQLiteConsulateRepository(databasePath()).getConsulate();
        boolean hadPendingRules = !restoredConsulate.getPendingRules().isEmpty();
        consulateWithoutRestart.executeHearing();
        restoredConsulate.executeHearing();

        assertAll(
                () -> assertFalse(hadPendingRules),
                () -> assertEquals(describe(consulateWithoutRestart), describe(restoredConsulate)),
                () -> assertEquals(2, restoredConsulate.getEffectiveRules()
                        .get(HomeDimension.SALARIA)
                        .get(LaneEntryType.PORTAL)
                        .getEntryRules()
                        .getEntryQuota()));
    }

    @Test
    void givenTwoSuccessiveSubmissions_whenRestartingAndHoldingHearing_thenLastSubmissionBecomesEffective() {
        Consulate consulate = createConsulateWithOpenLanes();
        consulate.submitRules(HomeDimension.SALARIA, lanes(portal(5, "40.00")));
        consulate.submitRules(HomeDimension.SALARIA, lanes(portal(7, "60.00")));
        new SQLiteConsulateRepository(databasePath()).save(consulate);

        Consulate restoredConsulate = new SQLiteConsulateRepository(databasePath()).getConsulate();
        restoredConsulate.executeHearing();

        Lane portal = restoredConsulate.getEffectiveRules().get(HomeDimension.SALARIA).get(LaneEntryType.PORTAL);
        assertAll(
                () -> assertEquals(7, portal.getEntryRules().getEntryQuota()),
                () -> assertEquals(new BigDecimal("60.00"), portal.getEntryRules().getCrossingFee()),
                () -> assertTrue(restoredConsulate.getPendingRules().isEmpty()));
    }

    @Test
    void givenServedLaneWithZeroQuota_whenRestarting_thenItStaysServedWithZeroQuota() {
        Consulate consulate = new Consulate();
        consulate.submitRules(HomeDimension.SALARIA, lanes(portal(0, "10.00")));
        consulate.addNightLog(new NightLog(FIRST_NIGHT, new Facts()));
        consulate.executeHearing();
        new SQLiteConsulateRepository(databasePath()).save(consulate);

        Consulate restoredConsulate = new SQLiteConsulateRepository(databasePath()).getConsulate();

        Lane portal = restoredConsulate.getEffectiveRules().get(HomeDimension.SALARIA).get(LaneEntryType.PORTAL);
        assertAll(
                () -> assertEquals(LaneStatus.SERVED, portal.getLaneStatus()),
                () -> assertEquals(0, portal.getEntryRules().getEntryQuota()),
                () -> assertEquals(new BigDecimal("10.00"), portal.getEntryRules().getCrossingFee()));
    }

    private Consulate createConsulateWithPortalAndEmptySubmissions() {
        Consulate consulate = createConsulateWithOpenLanes();
        consulate.submitRules(HomeDimension.SALARIA, lanes(portal(3, "90.00")));
        consulate.submitRules(HomeDimension.NIMBE, lanes());
        return consulate;
    }

    /**
     * Before pending_submission existed, each pending submission was stored with
     * the default closed lanes added and an empty submission had only those.
     */
    private void rewritePendingRulesInFormatBeforePendingSubmissions() throws SQLException {
        try (Connection connection = new SQLiteConnectionFactory(databasePath()).openConnection();
                Statement statement = connection.createStatement();
                PreparedStatement insertClosedLane = connection.prepareStatement("""
                        INSERT OR IGNORE INTO lane_rule (kind, dimension, lane, status, entry_quota, crossing_fee,
                            waiting_travellers, departure_threshold)
                        VALUES ('PENDING', ?, ?, 'CLOSED', NULL, NULL, 0, NULL)
                        """)) {
            statement.execute("DROP TABLE pending_submission");
            for (HomeDimension dimension : List.of(HomeDimension.SALARIA, HomeDimension.NIMBE)) {
                for (LaneEntryType laneEntryType : List.of(LaneEntryType.PORTAL, LaneEntryType.CURRENT,
                        LaneEntryType.CONVOY)) {
                    insertClosedLane.setString(1, dimension.name());
                    insertClosedLane.setString(2, laneEntryType.name());
                    insertClosedLane.executeUpdate();
                }
            }
        }
    }

    private Path databasePath() {
        return temporaryDirectory.resolve(DATABASE_FILE_NAME);
    }
}
