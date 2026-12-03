package ca.ulaval.glo4002.consulate.interfaces.rest.mappers;

import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.consulate.domain.ArrivalFact;
import ca.ulaval.glo4002.consulate.domain.DepartureFact;
import ca.ulaval.glo4002.consulate.domain.dimensions.HomeDimension;
import ca.ulaval.glo4002.consulate.domain.species.Merfolk;
import ca.ulaval.glo4002.consulate.domain.species.Species;
import ca.ulaval.glo4002.consulate.interfaces.rest.dto.request.FactItemRequest;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FactMapperTest {

    private static final String AN_EXISTENCE_NUMBER = "EX-4417-Q";
    private static final int A_MASS_KG = 100;
    private static final String AN_UNKNOWN_FACT_TYPE = "TRAVELLER_TELEPORTED";
    private static final Species MERFOLK = new Merfolk();

    private final FactMapper factMapper = new FactMapper();

    @Test
    void givenTravellerAdmission_whenToDomain_thenMapsTravellerInformation() {
        FactItemRequest request = new FactItemRequest(
                "TRAVELLER_ADMITTED", AN_EXISTENCE_NUMBER, "SALARIA", A_MASS_KG, "MERFOLK");

        ArrivalFact arrivalFact = (ArrivalFact) factMapper.toDomain(request);

        assertAll(
                () -> assertEquals(AN_EXISTENCE_NUMBER, arrivalFact.getExistenceNumber()),
                () -> assertEquals(HomeDimension.SALARIA, arrivalFact.getHomeDimension()),
                () -> assertEquals(MERFOLK, arrivalFact.getSpecies()),
                () -> assertEquals(A_MASS_KG, arrivalFact.getMassKg()));
    }

    @Test
    void givenTravellerDeparture_whenToDomain_thenMapsTravellerInfo() {
        FactItemRequest request = new FactItemRequest(
                "TRAVELLER_LEFT", AN_EXISTENCE_NUMBER, null, 0, null);

        DepartureFact departureFact = (DepartureFact) factMapper.toDomain(request);

        assertEquals(AN_EXISTENCE_NUMBER, departureFact.getExistenceNumber());
    }

    @Test
    void givenUnknownFactType_whenToDomain_thenThrows() {
        FactItemRequest request = new FactItemRequest(AN_UNKNOWN_FACT_TYPE, AN_EXISTENCE_NUMBER, null, 0, null);

        assertThrows(IllegalArgumentException.class, () -> factMapper.toDomain(request));
    }
}
