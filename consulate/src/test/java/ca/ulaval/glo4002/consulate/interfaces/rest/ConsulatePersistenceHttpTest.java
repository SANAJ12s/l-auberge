package ca.ulaval.glo4002.consulate.interfaces.rest;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.StreamSupport;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConsulatePersistenceHttpTest {

    private static final int OK = 200;
    private static final int ACCEPTED = 202;
    private static final String DATABASE_FILE_NAME = "consulate.db";
    private static final String SALARIA_RULES_PATH = "/dimensions/SALARIA/entry-rules";
    private static final String BOUCANIA_RULES_PATH = "/dimensions/BOUCANIA/entry-rules";
    private static final String DIMENSIONS_PATH = "/dimensions";
    private static final String STATUS_PATH = "/consulate";
    private static final String HEARINGS_PATH = "/hearings";
    private static final String LAST_HEARING_PATH = "/hearings/last";
    private static final String NIGHT_LOGS_PATH = "/night-logs";
    private static final String STATUS = "status";
    private static final List<String> FILE_PATHS = List.of(
            "/files/EX-P1/current",
            "/files/EX-P1/visits/1",
            "/files/EX-P3/current",
            "/files/EX-C1/current",
            "/files/EX-C2/current",
            "/files/EX-M1/current",
            "/files/EX-S1/current");

    private static final String FIRST_SALARIA_RULES = """
            {"lanes": [
                {"lane": "PORTAL", "entryQuota": 2, "crossingFee": 100.00},
                {"lane": "CURRENT", "entryQuota": 200, "crossingFee": 1000.00},
                {"lane": "CONVOY", "entryQuota": 4, "crossingFee": 100.00}
            ]}
            """;
    private static final String SECOND_SALARIA_RULES = """
            {"lanes": [{"lane": "PORTAL", "entryQuota": 3, "crossingFee": 90.00}]}
            """;
    private static final String BOUCANIA_RULES = """
            {"lanes": [{"lane": "PORTAL", "entryQuota": 5, "crossingFee": 30.00}]}
            """;
    private static final String FIRST_NIGHT_LOG = """
            {"night": 1, "facts": [
                %s, %s, %s, %s, %s, %s, %s, %s,
                {"type": "TRAVELLER_LEFT", "existenceNumber": "EX-P1"},
                {"type": "TRAVELLER_LEFT", "existenceNumber": "EX-P2"},
                {"type": "TRAVELLER_LEFT", "existenceNumber": "EX-P3"},
                {"type": "TRAVELLER_LEFT", "existenceNumber": "EX-C1"},
                {"type": "TRAVELLER_LEFT", "existenceNumber": "EX-C2"},
                {"type": "TRAVELLER_LEFT", "existenceNumber": "EX-C3"},
                {"type": "TRAVELLER_LEFT", "existenceNumber": "EX-M1"}
            ]}
            """.formatted(
            admission("EX-P1", "SALARIA", 75, "QUIDAM"),
            admission("EX-P2", "SALARIA", 75, "QUIDAM"),
            admission("EX-P3", "SALARIA", 75, "QUIDAM"),
            admission("EX-C1", "SALARIA", 120, "ONDIN"),
            admission("EX-C2", "SALARIA", 90, "ONDIN"),
            admission("EX-C3", "SALARIA", 60, "ONDIN"),
            admission("EX-M1", "SALARIA", 75, "MENHIR"),
            admission("EX-S1", "SALARIA", 75, "QUIDAM"));
    private static final String SECOND_NIGHT_LOG = """
            {"night": 2, "facts": [
                %s,
                {"type": "TRAVELLER_LEFT", "existenceNumber": "EX-P1"}
            ]}
            """.formatted(admission("EX-P1", "BOUCANIA", 80, "QUIDAM"));

    private final ObjectMapper objectMapper = new ObjectMapper()
            .enable(DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS);

    @TempDir
    private Path temporaryDirectory;

    @Test
    void givenMemoryPersistence_whenSubmittingRules_thenEffectiveRulesChangeOnlyAtNextHearing() throws Exception {
        try (ConsulateTestServer server = ConsulateTestServer.inMemory()) {
            assertRulesBecomeEffectiveOnlyAtNextHearing(server);
        }
    }

    @Test
    void givenSqlitePersistence_whenSubmittingRules_thenEffectiveRulesChangeOnlyAtNextHearing() throws Exception {
        try (ConsulateTestServer server = ConsulateTestServer.withSqlite(databasePath())) {
            assertRulesBecomeEffectiveOnlyAtNextHearing(server);
        }
    }

    @Test
    void givenSqlitePersistence_whenRestarting_thenEveryConsultationIsIdentical() throws Exception {
        ApiSnapshot snapshotBeforeRestart;
        try (ConsulateTestServer server = ConsulateTestServer.withSqlite(databasePath())) {
            submitHistory(server);
            snapshotBeforeRestart = snapshot(server);
        }

        try (ConsulateTestServer restartedServer = ConsulateTestServer.withSqlite(databasePath())) {
            ApiSnapshot snapshotAfterRestart = snapshot(restartedServer);

            assertAll(
                    () -> assertEquals(snapshotBeforeRestart.status(), snapshotAfterRestart.status()),
                    () -> assertEquals(snapshotBeforeRestart.lastHearing(), snapshotAfterRestart.lastHearing()),
                    () -> assertEquals(snapshotBeforeRestart.files(), snapshotAfterRestart.files()),
                    () -> assertEquals(snapshotBeforeRestart.lanes(), snapshotAfterRestart.lanes()));
        }
    }

    @Test
    void givenSqliteRestartBeforeHearing_whenHoldingHearing_thenResultMatchesMemoryWithoutRestart() throws Exception {
        try (ConsulateTestServer sqliteServer = ConsulateTestServer.withSqlite(databasePath())) {
            submitHistory(sqliteServer);
        }

        try (ConsulateTestServer memoryServer = ConsulateTestServer.inMemory();
                ConsulateTestServer restartedSqliteServer = ConsulateTestServer.withSqlite(databasePath())) {
            submitHistory(memoryServer);

            assertEquals(OK, memoryServer.post(HEARINGS_PATH, null).statusCode());
            assertEquals(OK, restartedSqliteServer.post(HEARINGS_PATH, null).statusCode());

            ApiSnapshot memorySnapshot = snapshot(memoryServer);
            ApiSnapshot sqliteSnapshot = snapshot(restartedSqliteServer);
            JsonNode returningTravellerFile = objectMapper.readTree(sqliteSnapshot.files().getFirst());
            assertAll(
                    () -> assertEquals(memorySnapshot.status(), sqliteSnapshot.status()),
                    () -> assertEquals(memorySnapshot.files(), sqliteSnapshot.files()),
                    () -> assertEquals(memorySnapshot.lanes(), sqliteSnapshot.lanes()),
                    () -> assertEquals(crossingsByLane(memorySnapshot), crossingsByLane(sqliteSnapshot)),
                    () -> assertEquals(lastHearingWithoutCrossings(memorySnapshot),
                            lastHearingWithoutCrossings(sqliteSnapshot)),
                    () -> assertEquals(0, new BigDecimal("30.00")
                            .compareTo(returningTravellerFile.get("feePaid").decimalValue())));
        }
    }

    private void assertRulesBecomeEffectiveOnlyAtNextHearing(ConsulateTestServer server) throws Exception {
        assertEquals(ACCEPTED, server.put(SALARIA_RULES_PATH, FIRST_SALARIA_RULES).statusCode());

        Map<String, JsonNode> lanesBeforeHearing = lanesByDimensionAndLane(server);
        server.post(HEARINGS_PATH, null);
        assertEquals(ACCEPTED, server.put(SALARIA_RULES_PATH, SECOND_SALARIA_RULES).statusCode());
        Map<String, JsonNode> lanesAfterFirstHearing = lanesByDimensionAndLane(server);
        server.post(HEARINGS_PATH, null);
        Map<String, JsonNode> lanesAfterSecondHearing = lanesByDimensionAndLane(server);

        JsonNode convoyAfterFirstHearing = lanesAfterFirstHearing.get("SALARIA/CONVOY");
        JsonNode convoyAfterSecondHearing = lanesAfterSecondHearing.get("SALARIA/CONVOY");
        assertAll(
                () -> assertEquals("CLOSED", lanesBeforeHearing.get("SALARIA/PORTAL").get(STATUS).asText()),
                () -> assertEquals("SERVED", lanesAfterFirstHearing.get("SALARIA/PORTAL").get(STATUS).asText()),
                () -> assertEquals(2, lanesAfterFirstHearing.get("SALARIA/PORTAL").get("entryQuota").asInt()),
                () -> assertEquals("SERVED", convoyAfterFirstHearing.get(STATUS).asText()),
                () -> assertEquals(2, convoyAfterFirstHearing.get("departureThreshold").asInt()),
                () -> assertEquals(3, lanesAfterSecondHearing.get("SALARIA/PORTAL").get("entryQuota").asInt()),
                () -> assertEquals("CLOSED", convoyAfterSecondHearing.get(STATUS).asText()),
                () -> assertTrue(convoyAfterSecondHearing.get("departureThreshold").isNull()),
                () -> assertTrue(convoyAfterSecondHearing.get("crossingFee").isNull()));
    }

    private void submitHistory(ConsulateTestServer server) throws Exception {
        assertEquals(ACCEPTED, server.put(SALARIA_RULES_PATH, FIRST_SALARIA_RULES).statusCode());
        assertEquals(ACCEPTED, server.post(NIGHT_LOGS_PATH, FIRST_NIGHT_LOG).statusCode());
        assertEquals(OK, server.post(HEARINGS_PATH, null).statusCode());
        assertEquals(ACCEPTED, server.post(NIGHT_LOGS_PATH, SECOND_NIGHT_LOG).statusCode());
        assertEquals(ACCEPTED, server.put(BOUCANIA_RULES_PATH, BOUCANIA_RULES).statusCode());
        assertEquals(ACCEPTED, server.put(SALARIA_RULES_PATH, SECOND_SALARIA_RULES).statusCode());
    }

    private ApiSnapshot snapshot(ConsulateTestServer server) throws Exception {
        List<String> files = new ArrayList<>();
        for (String filePath : FILE_PATHS) {
            files.add(server.get(filePath).body());
        }
        return new ApiSnapshot(
                server.get(STATUS_PATH).body(),
                server.get(LAST_HEARING_PATH).body(),
                files,
                lanesByDimensionAndLane(server));
    }

    private Map<String, JsonNode> lanesByDimensionAndLane(ConsulateTestServer server) throws Exception {
        Map<String, JsonNode> lanes = new HashMap<>();
        for (JsonNode dimension : objectMapper.readTree(server.get(DIMENSIONS_PATH).body())) {
            for (JsonNode lane : dimension.get("lanes")) {
                lanes.put(dimension.get("dimension").asText() + "/" + lane.get("lane").asText(), lane);
            }
        }
        return lanes;
    }

    private Map<String, JsonNode> crossingsByLane(ApiSnapshot snapshot) throws Exception {
        Map<String, JsonNode> crossings = new HashMap<>();
        StreamSupport.stream(objectMapper.readTree(snapshot.lastHearing()).get("crossings").spliterator(), false)
                .forEach(crossing -> crossings.put(
                        crossing.get("dimension").asText() + "/" + crossing.get("lane").asText(), crossing));
        return crossings;
    }

    private JsonNode lastHearingWithoutCrossings(ApiSnapshot snapshot) throws Exception {
        JsonNode lastHearing = objectMapper.readTree(snapshot.lastHearing());
        ((ObjectNode) lastHearing).remove("crossings");
        return lastHearing;
    }

    private static String admission(String existenceNumber, String dimension, int massKg, String species) {
        return """
                {"type": "TRAVELLER_ADMITTED", "existenceNumber": "%s", "dimension": "%s", \
                "massKg": %d, "species": "%s"}""".formatted(existenceNumber, dimension, massKg, species);
    }

    private Path databasePath() {
        return temporaryDirectory.resolve(DATABASE_FILE_NAME);
    }

    private record ApiSnapshot(String status, String lastHearing, List<String> files, Map<String, JsonNode> lanes) {
    }
}
