package ca.ulaval.glo4002.consulate.domain;

import java.util.List;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FactsTest {

    private static final Fact A_FACT = new DepartureFact("EX-01");
    private static final Fact ANOTHER_FACT = new DepartureFact("EX-02");

    @Test
    void whenAddingFacts_thenKeepsThemInTheOrderTheyWereAdded() {
        Facts facts = new Facts();

        facts.addFact(ANOTHER_FACT);
        facts.addFact(A_FACT);

        assertEquals(List.of(ANOTHER_FACT, A_FACT), facts.toList());
    }

    @Test
    void whenGettingFacts_thenReturnedListCannotBeModified() {
        List<Fact> returnedFacts = new Facts().toList();

        assertThrows(UnsupportedOperationException.class, () -> returnedFacts.add(A_FACT));
    }
}
