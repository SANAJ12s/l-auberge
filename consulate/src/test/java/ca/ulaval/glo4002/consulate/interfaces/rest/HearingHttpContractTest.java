package ca.ulaval.glo4002.consulate.interfaces.rest;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.stream.StreamSupport;

import org.eclipse.jetty.ee10.servlet.ServletContextHandler;
import org.eclipse.jetty.ee10.servlet.ServletHolder;
import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.server.ServerConnector;
import org.glassfish.jersey.servlet.ServletContainer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import ca.ulaval.glo4002.consulate.ApplicationServer;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HearingHttpContractTest {

    private static final int OK = 200;
    private static final int ACCEPTED = 202;
    private static final int NOT_FOUND = 404;

    private static final String LAST_HEARING_PATH = "/hearings/last";
    private static final String FEE_PER_UNIT = "feePerUnit";
    private static final String COLLECTED = "collected";
    private static final String FEE_PAID = "feePaid";

    private static final String ENTRY_RULES = """
            {"lanes": [
                {"lane": "PORTAL", "entryQuota": 2, "crossingFee": 100.00},
                {"lane": "CURRENT", "entryQuota": 200, "crossingFee": 1000.00},
                {"lane": "CONVOY", "entryQuota": 4, "crossingFee": 100.00}
            ]}
            """;

    private static final String NIGHT_LOG = """
            {"night": 1, "facts": [
                %s, %s, %s,
                %s, %s, %s,
                %s,
                {"type": "TRAVELLER_LEFT", "existenceNumber": "EX-P1"},
                {"type": "TRAVELLER_LEFT", "existenceNumber": "EX-P2"},
                {"type": "TRAVELLER_LEFT", "existenceNumber": "EX-P3"},
                {"type": "TRAVELLER_LEFT", "existenceNumber": "EX-C1"},
                {"type": "TRAVELLER_LEFT", "existenceNumber": "EX-C2"},
                {"type": "TRAVELLER_LEFT", "existenceNumber": "EX-C3"},
                {"type": "TRAVELLER_LEFT", "existenceNumber": "EX-M1"}
            ]}
            """.formatted(
            admission("EX-P1", 75, "QUIDAM"),
            admission("EX-P2", 75, "QUIDAM"),
            admission("EX-P3", 75, "QUIDAM"),
            admission("EX-C1", 120, "ONDIN"),
            admission("EX-C2", 90, "ONDIN"),
            admission("EX-C3", 60, "ONDIN"),
            admission("EX-M1", 75, "MENHIR"));

    private final HttpClient client = HttpClient.newHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper()
            .enable(DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS);

    private Server server;
    private String baseUrl;

    @BeforeEach
    void startServer() throws Exception {
        server = new Server(0);
        ServletContextHandler contextHandler = new ServletContextHandler("/");
        contextHandler.addServlet(new ServletHolder(new ServletContainer(ApplicationServer.createResourceConfig())),
                "/*");
        server.setHandler(contextHandler);
        server.start();
        baseUrl = "http://localhost:" + ((ServerConnector) server.getConnectors()[0]).getLocalPort();
    }

    @AfterEach
    void stopServer() throws Exception {
        server.stop();
    }

    @Test
    void givenNoHearingHeld_whenGettingLastHearing_thenReturnsNotFound() throws Exception {
        HttpResponse<String> response = send("GET", LAST_HEARING_PATH, null);

        assertEquals(NOT_FOUND, response.statusCode());
    }

    @Test
    void givenTravellersOnEveryLane_whenHoldingHearing_thenLastHearingExposesLaneSpecificFees() throws Exception {
        assertEquals(ACCEPTED, send("PUT", "/dimensions/SALARIA/entry-rules", ENTRY_RULES).statusCode());
        assertEquals(ACCEPTED, send("POST", "/night-logs", NIGHT_LOG).statusCode());

        HttpResponse<String> hearingResponse = send("POST", "/hearings", null);
        HttpResponse<String> lastHearingResponse = send("GET", LAST_HEARING_PATH, null);

        assertEquals(OK, hearingResponse.statusCode());
        assertEquals(1, objectMapper.readTree(hearingResponse.body()).get("number").asInt());
        assertEquals(OK, lastHearingResponse.statusCode());
        JsonNode report = objectMapper.readTree(lastHearingResponse.body());
        JsonNode portal = findCrossing(report, "PORTAL");
        JsonNode current = findCrossing(report, "CURRENT");
        JsonNode convoy = findCrossing(report, "CONVOY");
        assertAll(
                () -> assertEquals(1, report.get("number").asInt()),
                () -> assertEquals(List.of(1), objectMapper.convertValue(report.get("nightsRead"), List.class)),
                () -> assertSameAmount("1100.80", report.get("totalCollected")),
                () -> assertCrossing(portal, "PER_TRAVELLER", 2, 2, 0, "100.00", "50.00", "100.00"),
                () -> assertEquals(List.of("EX-P1", "EX-P2"), boardedTravellers(portal)),
                () -> assertCrossing(current, "PER_KG", 200, 180, 20, "1000.00", "5.56", "1000.80"),
                () -> assertEquals(List.of("EX-C1", "EX-C3"), boardedTravellers(current)),
                () -> assertCrossing(convoy, "PER_TRAVELLER", 4, 0, 4, "100.00", null, null),
                () -> assertEquals(List.of(), boardedTravellers(convoy)),
                () -> assertFalse(portal.has("feePerTraveller")));
    }

    @Test
    void givenCurrentCrossing_whenGettingPassageFiles_thenOnlyBoardedTravellersPaidTheirMass() throws Exception {
        send("PUT", "/dimensions/SALARIA/entry-rules", ENTRY_RULES);
        send("POST", "/night-logs", NIGHT_LOG);
        send("POST", "/hearings", null);

        JsonNode heavyFile = getCurrentFile("EX-C1");
        JsonNode waitingFile = getCurrentFile("EX-C2");
        JsonNode lightFile = getCurrentFile("EX-C3");

        assertAll(
                () -> assertSameAmount("667.20", heavyFile.get(FEE_PAID)),
                () -> assertSameAmount("333.60", lightFile.get(FEE_PAID)),
                () -> assertEquals("TO_BOARD", waitingFile.get("status").asText()),
                () -> assertTrue(waitingFile.get(FEE_PAID).isNull()));
    }

    private static String admission(String existenceNumber, int massKg, String species) {
        return """
                {"type": "TRAVELLER_ADMITTED", "existenceNumber": "%s", "dimension": "SALARIA", \
                "massKg": %d, "species": "%s"}""".formatted(existenceNumber, massKg, species);
    }

    private void assertCrossing(JsonNode crossing, String feeUnit, int entryQuota, int quotaUsed, int quotaLost,
            String crossingFee, String feePerUnit, String collected) {
        assertEquals("SALARIA", crossing.get("dimension").asText());
        assertEquals(feeUnit, crossing.get("feeUnit").asText());
        assertEquals(entryQuota, crossing.get("entryQuota").asInt());
        assertEquals(quotaUsed, crossing.get("quotaUsed").asInt());
        assertEquals(quotaLost, crossing.get("quotaLost").asInt());
        assertSameAmount(crossingFee, crossing.get("crossingFee"));
        assertMoney(feePerUnit, crossing, FEE_PER_UNIT);
        assertMoney(collected, crossing, COLLECTED);
    }

    private void assertMoney(String expected, JsonNode crossing, String field) {
        assertTrue(crossing.has(field), field + " must be present");
        if (expected == null) {
            assertTrue(crossing.get(field).isNull(), field + " must be null");
        } else {
            assertSameAmount(expected, crossing.get(field));
        }
    }

    private void assertSameAmount(String expected, JsonNode actual) {
        assertTrue(actual.isNumber(), actual + " must be a number");
        assertEquals(0, new BigDecimal(expected).compareTo(actual.decimalValue()),
                () -> "expected amount " + expected + " but was " + actual.decimalValue());
    }

    private JsonNode findCrossing(JsonNode report, String lane) {
        return StreamSupport.stream(report.get("crossings").spliterator(), false)
                .filter(crossing -> lane.equals(crossing.get("lane").asText()))
                .findFirst()
                .orElseThrow();
    }

    private List<String> boardedTravellers(JsonNode crossing) {
        return StreamSupport.stream(crossing.get("boardedTravellers").spliterator(), false)
                .map(JsonNode::asText)
                .toList();
    }

    private JsonNode getCurrentFile(String existenceNumber) throws IOException, InterruptedException {
        return objectMapper.readTree(send("GET", "/files/" + existenceNumber + "/current", null).body());
    }

    private HttpResponse<String> send(String method, String path, String jsonBody)
            throws IOException, InterruptedException {
        HttpRequest.BodyPublisher body = jsonBody == null
                ? HttpRequest.BodyPublishers.noBody()
                : HttpRequest.BodyPublishers.ofString(jsonBody);
        HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + path))
                .header("Content-Type", "application/json")
                .method(method, body)
                .build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }
}
