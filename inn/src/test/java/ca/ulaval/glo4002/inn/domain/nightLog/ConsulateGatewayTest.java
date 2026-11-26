package ca.ulaval.glo4002.inn.domain.nightLog;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.inn.domain.species.SpeciesType;
import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.HomeDimension;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

public abstract class ConsulateGatewayTest {

    private static final int A_NIGHT = 5;
    private static final ExistenceNumber AN_ARRIVING_TRAVELLER = new ExistenceNumber("EX-4417-Q");
    private static final ExistenceNumber A_LEAVING_TRAVELLER = new ExistenceNumber("EX-1234-A");
    private static final int A_MASS_KG = 70;

    private ConsulateGateway gateway;

    protected abstract ConsulateGateway createConsulateGateway();

    @BeforeEach
    void setUp() {
        gateway = createConsulateGateway();
    }

    @Test
    void givenALoadedNightLog_whenTransmitNightLog_thenNoExceptionIsThrown() {
        NightLog loadedNightLog = aLoadedNightLog();

        assertDoesNotThrow(() -> gateway.transmitNightLog(loadedNightLog));
    }

    private NightLog aLoadedNightLog() {
        FactLog factLog = new FactLog();
        factLog.addFact(new ArrivalFact(AN_ARRIVING_TRAVELLER, HomeDimension.SALARIA, A_MASS_KG, SpeciesType.QUIDAM));
        factLog.addFact(new DepartureFact(A_LEAVING_TRAVELLER));
        return new NightLog(A_NIGHT, factLog);
    }
}
