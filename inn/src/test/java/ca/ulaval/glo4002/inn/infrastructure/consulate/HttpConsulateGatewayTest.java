package ca.ulaval.glo4002.inn.infrastructure.consulate;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import com.sun.net.httpserver.HttpServer;

import ca.ulaval.glo4002.inn.domain.nightLog.DepartureFact;
import ca.ulaval.glo4002.inn.domain.nightLog.Facts;
import ca.ulaval.glo4002.inn.domain.nightLog.NightLog;
import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

class HttpConsulateGatewayTest {

    private static final int A_NIGHT = 5;
    private static final String A_LEAVING_TRAVELLER = "EX-1234-A";
    private static final String LOCAL_CONSULATE_URL = "http://localhost:";
    private static final String UNREACHABLE_CONSULATE_URL = "http://localhost:1";
    private static final String NIGHT_LOGS_PATH = "/night-logs";
    private static final String JSON_CONTENT_TYPE = "application/json";
    private static final String A_NIGHT_LOG_WITH_A_DEPARTURE_JSON = "{\"night\":5,\"facts\":[{\"type\":\"TRAVELLER_LEFT\",\"existenceNumber\":\"EX-1234-A\"}]}";
    private static final int ACCEPTED = 202;
    private static final int NO_RESPONSE_BODY = -1;

    private HttpServer consulate;
    private volatile String receivedPath;
    private volatile String receivedContentType;
    private volatile String receivedBody;

    @BeforeEach
    void setUp() throws IOException {
        consulate = HttpServer.create(new InetSocketAddress(0), 0);
        consulate.createContext("/", exchange -> {
            receivedPath = exchange.getRequestURI().getPath();
            receivedContentType = exchange.getRequestHeaders().getFirst("Content-Type");
            receivedBody = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(ACCEPTED, NO_RESPONSE_BODY);
            exchange.close();
        });
        consulate.start();
    }

    @AfterEach
    void tearDown() {
        consulate.stop(0);
    }

    @Test
    void whenTransmitNightLog_thenNightLogIsPostedAsJsonToNightLogsPath() {
        HttpConsulateGateway gateway = new HttpConsulateGateway(LOCAL_CONSULATE_URL + consulate.getAddress().getPort());

        gateway.transmitNightLog(aNightLogWithADeparture());

        assertEquals(NIGHT_LOGS_PATH, receivedPath);
        assertEquals(JSON_CONTENT_TYPE, receivedContentType);
        assertEquals(A_NIGHT_LOG_WITH_A_DEPARTURE_JSON, receivedBody);
    }

    @Test
    void givenUnreachableConsulate_whenTransmitNightLog_thenNoExceptionIsThrown() {
        HttpConsulateGateway gateway = new HttpConsulateGateway(UNREACHABLE_CONSULATE_URL);

        assertDoesNotThrow(() -> gateway.transmitNightLog(aNightLogWithADeparture()));
    }

    private NightLog aNightLogWithADeparture() {
        Facts facts = new Facts();
        facts.addFact(new DepartureFact(new ExistenceNumber(A_LEAVING_TRAVELLER)));
        return new NightLog(A_NIGHT, facts);
    }
}
