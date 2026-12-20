package ca.ulaval.glo4002.inn.infrastructure.consulate;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import ca.ulaval.glo4002.inn.domain.nightLog.ConsulateGateway;
import ca.ulaval.glo4002.inn.domain.nightLog.ConsulateGatewayTest;
import ca.ulaval.glo4002.inn.domain.nightLog.FactLog;
import ca.ulaval.glo4002.inn.domain.nightLog.NightLog;
import ca.ulaval.glo4002.inn.infrastructure.consulate.dto.FactItemRequest;
import ca.ulaval.glo4002.inn.infrastructure.consulate.dto.NightLogsRequest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class HttpConsulateGatewayTest extends ConsulateGatewayTest {

    private static final String UNREACHABLE_CONSULATE_URL = "http://localhost:1";
    private static final String NIGHT_LOGS_PATH = "/night-logs";
    private static final String ORIGIN_SECRET_HEADER = "X-Origin-Secret";
    private static final String AN_ORIGIN_SECRET = "an-origin-secret";
    private static final NightLog A_NIGHT_LOG = new NightLog(5, new FactLog());
    private static final NightLogsRequest A_NIGHT_LOG_REQUEST = new NightLogsRequest(5, List.of(
            new FactItemRequest("TRAVELLER_ADMITTED", "EX-4417-Q", "SALARIA", 70, "QUIDAM"),
            new FactItemRequest("TRAVELLER_LEFT", "EX-1234-A", null, null, null)));
    private static final String A_NIGHT_LOG_JSON = """
            {"night": 5, "facts": [
              {"type": "TRAVELLER_ADMITTED", "existenceNumber": "EX-4417-Q", "dimension": "SALARIA",
               "massKg": 70, "species": "QUIDAM"},
              {"type": "TRAVELLER_LEFT", "existenceNumber": "EX-1234-A"}]}
            """;

    private final ObjectMapper json = new ObjectMapper();
    private final NightLogsMapper nightLogsMapper = mock(NightLogsMapper.class);

    private HttpServer fakeConsulate;
    private String receivedPath;
    private String receivedBody;
    private String receivedOriginSecret;
    private HttpConsulateGateway gateway;

    @Override
    protected ConsulateGateway createConsulateGateway() {
        return new HttpConsulateGateway(UNREACHABLE_CONSULATE_URL, new NightLogsMapper(new FactMapper()));
    }

    @BeforeEach
    void startFakeConsulate() throws IOException {
        fakeConsulate = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        fakeConsulate.createContext("/", this::recordRequest);
        fakeConsulate.start();
        gateway = new HttpConsulateGateway("http://localhost:" + fakeConsulate.getAddress().getPort(), nightLogsMapper);
        when(nightLogsMapper.toRequest(A_NIGHT_LOG)).thenReturn(A_NIGHT_LOG_REQUEST);
    }

    @AfterEach
    void stopFakeConsulate() {
        fakeConsulate.stop(0);
    }

    @Test
    void givenANightLog_whenTransmitNightLog_thenPostsToNightLogs() {
        gateway.transmitNightLog(A_NIGHT_LOG);

        assertEquals(NIGHT_LOGS_PATH, receivedPath);
    }

    @Test
    void givenANightLog_whenTransmitNightLog_thenPostsTheMappedNightLogAsJson() throws IOException {
        gateway.transmitNightLog(A_NIGHT_LOG);

        assertEquals(json.readTree(A_NIGHT_LOG_JSON), json.readTree(receivedBody));
    }

    @Test
    void givenAnOriginSecret_whenTransmitNightLog_thenSendsTheOriginSecretHeader() {
        HttpConsulateGateway protectedGateway = new HttpConsulateGateway(fakeConsulateUrl(), nightLogsMapper,
                AN_ORIGIN_SECRET);

        protectedGateway.transmitNightLog(A_NIGHT_LOG);

        assertEquals(AN_ORIGIN_SECRET, receivedOriginSecret);
    }

    @Test
    void givenNoOriginSecret_whenTransmitNightLog_thenSendsNoOriginSecretHeader() {
        gateway.transmitNightLog(A_NIGHT_LOG);

        assertNull(receivedOriginSecret);
    }

    private String fakeConsulateUrl() {
        return "http://localhost:" + fakeConsulate.getAddress().getPort();
    }

    private void recordRequest(HttpExchange exchange) throws IOException {
        receivedPath = exchange.getRequestMethod().equals("POST") ? exchange.getRequestURI().getPath() : null;
        receivedOriginSecret = exchange.getRequestHeaders().getFirst(ORIGIN_SECRET_HEADER);
        receivedBody = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(202, -1);
        exchange.close();
    }
}
