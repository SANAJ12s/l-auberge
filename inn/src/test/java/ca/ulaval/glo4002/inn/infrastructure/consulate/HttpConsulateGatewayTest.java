package ca.ulaval.glo4002.inn.infrastructure.consulate;

import ca.ulaval.glo4002.inn.domain.nightLog.ConsulateGateway;
import ca.ulaval.glo4002.inn.domain.nightLog.ConsulateGatewayTest;

class HttpConsulateGatewayTest extends ConsulateGatewayTest {

    private static final String UNREACHABLE_CONSULATE_URL = "http://localhost:1";

    @Override
    protected ConsulateGateway createConsulateGateway() {
        return new HttpConsulateGateway(UNREACHABLE_CONSULATE_URL);
    }
}
