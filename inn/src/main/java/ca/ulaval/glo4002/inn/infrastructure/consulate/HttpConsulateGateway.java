package ca.ulaval.glo4002.inn.infrastructure.consulate;

import java.util.concurrent.TimeUnit;

import ca.ulaval.glo4002.inn.domain.nightLog.ConsulateGateway;
import ca.ulaval.glo4002.inn.domain.nightLog.NightLog;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.client.Invocation;
import jakarta.ws.rs.client.WebTarget;

public class HttpConsulateGateway implements ConsulateGateway {

    private static final String NIGHT_LOGS_PATH = "night-logs";
    private static final long TIMEOUT_SECONDS = 2;
    // Must match the consulate's OriginSecretFilter: lets the inn through when the
    // consulate only accepts proxied calls.
    private static final String ORIGIN_SECRET_HEADER = "X-Origin-Secret";

    private final WebTarget nightLogsTarget;
    private final NightLogsMapper nightLogsMapper;
    private final String originSecret;

    public HttpConsulateGateway(String consulateUrl, NightLogsMapper nightLogsMapper) {
        this(consulateUrl, nightLogsMapper, null);
    }

    public HttpConsulateGateway(String consulateUrl, NightLogsMapper nightLogsMapper, String originSecret) {
        this.nightLogsTarget = ClientBuilder.newBuilder()
                .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .build()
                .target(consulateUrl)
                .path(NIGHT_LOGS_PATH);
        this.nightLogsMapper = nightLogsMapper;
        this.originSecret = originSecret;
    }

    @Override
    public void transmitNightLog(NightLog nightLog) {
        try {
            Invocation.Builder request = nightLogsTarget.request();
            if (originSecret != null && !originSecret.isBlank()) {
                request.header(ORIGIN_SECRET_HEADER, originSecret);
            }
            request.post(Entity.json(nightLogsMapper.toRequest(nightLog))).close();
        } catch (ProcessingException ignored) {
        }
    }
}
