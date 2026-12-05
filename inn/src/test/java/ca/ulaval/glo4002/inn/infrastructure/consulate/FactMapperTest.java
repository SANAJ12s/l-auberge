package ca.ulaval.glo4002.inn.infrastructure.consulate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.inn.domain.nightLog.ArrivalFact;
import ca.ulaval.glo4002.inn.domain.nightLog.DepartureFact;
import ca.ulaval.glo4002.inn.domain.species.SpeciesType;
import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.HomeDimension;
import ca.ulaval.glo4002.inn.infrastructure.consulate.dto.FactItemRequest;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FactMapperTest {

    private static final String AN_ARRIVING_TRAVELLER = "EX-4417-Q";
    private static final int A_MASS_KG = 100;
    private static final SpeciesType A_SPECIES = SpeciesType.MENHIR;
    private static final ArrivalFact AN_ARRIVAL_FACT = new ArrivalFact(new ExistenceNumber(AN_ARRIVING_TRAVELLER),
            HomeDimension.SALARIA, A_MASS_KG, A_SPECIES);
    private static final String A_LEAVING_TRAVELLER = "EX-1234-A";
    private static final DepartureFact A_DEPARTURE_FACT = new DepartureFact(new ExistenceNumber(A_LEAVING_TRAVELLER));

    private FactMapper factMapper;

    @BeforeEach
    void setUp() {
        factMapper = new FactMapper();
    }

    @Test
    void givenOrdinaryArrivalFact_whenToRequest_thenRequestKeepsDimensionMassAndSpecies() {
        FactItemRequest request = factMapper.toRequest(AN_ARRIVAL_FACT);

        assertEquals(new FactItemRequest("TRAVELLER_ADMITTED", AN_ARRIVING_TRAVELLER, "SALARIA", A_MASS_KG,
                A_SPECIES.name()), request);
    }

    @Test
    void givenMetamorphArrivalFact_whenToRequest_thenRequestUsesQuidam() {
        ArrivalFact metamorphArrival = new ArrivalFact(new ExistenceNumber(AN_ARRIVING_TRAVELLER),
                HomeDimension.SALARIA, A_MASS_KG, SpeciesType.METAMORPH);

        FactItemRequest request = factMapper.toRequest(metamorphArrival);

        assertEquals(SpeciesType.QUIDAM.name(), request.species());
    }

    @Test
    void givenDepartureFact_whenToRequest_thenFactItemRequestHasNoDimensionNorMass() {
        FactItemRequest request = factMapper.toRequest(A_DEPARTURE_FACT);

        assertEquals(new FactItemRequest("TRAVELLER_LEFT", A_LEAVING_TRAVELLER, null, null, null), request);
    }
}
