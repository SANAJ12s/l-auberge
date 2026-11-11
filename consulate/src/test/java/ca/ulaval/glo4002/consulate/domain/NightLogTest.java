package ca.ulaval.glo4002.consulate.domain;

import java.util.List;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class NightLogTest {

    private static final int A_NIGHT = 4;
    private static final Fact A_FACT = new DepartureFact("EX-01");
    private static final Fact A_LATE_FACT = new DepartureFact("EX-02");

    @Test
    void givenFactsAddedAfterConstruction_whenGettingFacts_thenNightLogKeepsItsOriginalFacts() {
        Facts facts = new Facts();
        facts.addFact(A_FACT);
        NightLog nightLog = new NightLog(A_NIGHT, facts);

        facts.addFact(A_LATE_FACT);

        assertEquals(List.of(A_FACT), nightLog.getFacts());
    }
}
