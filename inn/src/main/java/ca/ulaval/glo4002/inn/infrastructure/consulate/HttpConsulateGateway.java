package ca.ulaval.glo4002.inn.infrastructure.consulate;

import java.util.concurrent.TimeUnit;

import ca.ulaval.glo4002.inn.domain.nightLog.ConsulateGateway;
import ca.ulaval.glo4002.inn.domain.nightLog.NightLog;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.client.WebTarget;

public class HttpConsulateGateway implements ConsulateGateway {

    private static final String NIGHT_LOGS_PATH = "night-logs";
    private static final long TIMEOUT_SECONDS = 2;

    private final WebTarget nightLogsTarget;
    private final NightLogsMapper nightLogsMapper;

    public HttpConsulateGateway(String consulateUrl, NightLogsMapper nightLogsMapper) {
        this.nightLogsTarget = ClientBuilder.newBuilder()
                .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .build()
                .target(consulateUrl)
                .path(NIGHT_LOGS_PATH);
        this.nightLogsMapper = nightLogsMapper;
    }

    @Override
    public void transmitNightLog(NightLog nightLog) {
        try {
            nightLogsTarget.request().post(Entity.json(nightLogsMapper.toRequest(nightLog))).close();
        } catch (ProcessingException ignored) {
        }
    }
}
