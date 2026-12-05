package ca.ulaval.glo4002.inn.infrastructure.consulate;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.nightLog.ArrivalFact;
import ca.ulaval.glo4002.inn.domain.nightLog.DepartureFact;
import ca.ulaval.glo4002.inn.domain.nightLog.FactLog;
import ca.ulaval.glo4002.inn.domain.nightLog.NightLog;
import ca.ulaval.glo4002.inn.domain.species.SpeciesType;
import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.HomeDimension;
import ca.ulaval.glo4002.inn.infrastructure.consulate.dto.FactItemRequest;
import ca.ulaval.glo4002.inn.infrastructure.consulate.dto.NightLogsRequest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NightLogsMapperTest {

    private static final int A_NIGHT = 5;
    private static final String AN_ARRIVING_TRAVELLER = "EX-4417-Q";
    private static final String A_LEAVING_TRAVELLER = "EX-1234-A";
    private static final int A_MASS_KG = 100;
    private static final SpeciesType A_SPECIES = SpeciesType.QUIDAM;
    private static final ArrivalFact AN_ARRIVAL_FACT = new ArrivalFact(new ExistenceNumber(AN_ARRIVING_TRAVELLER),
            HomeDimension.SALARIA, A_MASS_KG, A_SPECIES);
    private static final DepartureFact A_DEPARTURE_FACT = new DepartureFact(new ExistenceNumber(A_LEAVING_TRAVELLER));
    private static final FactItemRequest AN_ARRIVAL_REQUEST = new FactItemRequest("TRAVELLER_ADMITTED",
            AN_ARRIVING_TRAVELLER, "SALARIA", A_MASS_KG, A_SPECIES.name());
    private static final FactItemRequest A_DEPARTURE_REQUEST = new FactItemRequest("TRAVELLER_LEFT",
            A_LEAVING_TRAVELLER, null, null, null);

    @Mock
    private FactMapper factMapper;

    @InjectMocks
    private NightLogsMapper nightLogsMapper;

    @Test
    void whenToRequest_thenRequestIsForTheLogNight() {
        NightLogsRequest request = nightLogsMapper.toRequest(new NightLog(A_NIGHT, new FactLog()));

        assertEquals(A_NIGHT, request.night());
    }

    @Test
    void givenSeveralFacts_whenToRequest_thenFactRequestsKeepTheirOrder() {
        FactLog factLog = new FactLog();
        factLog.addFact(AN_ARRIVAL_FACT);
        factLog.addFact(A_DEPARTURE_FACT);
        when(factMapper.toRequest(AN_ARRIVAL_FACT)).thenReturn(AN_ARRIVAL_REQUEST);
        when(factMapper.toRequest(A_DEPARTURE_FACT)).thenReturn(A_DEPARTURE_REQUEST);

        NightLogsRequest request = nightLogsMapper.toRequest(new NightLog(A_NIGHT, factLog));

        assertEquals(List.of(AN_ARRIVAL_REQUEST, A_DEPARTURE_REQUEST), request.facts());
    }
}
