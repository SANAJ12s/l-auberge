package ca.ulaval.glo4002.consulate.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertSame;

public abstract class ConsulateRepositoryTest {

    private static final int A_NIGHT = 1;

    private ConsulateRepository repository;

    protected abstract ConsulateRepository createConsulateRepository();

    @BeforeEach
    void setUp() {
        repository = createConsulateRepository();
    }

    @Test
    void givenALoadedConsulate_whenSave_thenGetConsulateReturnsTheSavedConsulate() {
        Consulate loadedConsulate = aLoadedConsulate();

        repository.save(loadedConsulate);

        assertSame(loadedConsulate, repository.getConsulate());
    }

    private Consulate aLoadedConsulate() {
        Consulate consulate = new Consulate();
        consulate.addNightLog(new NightLog(A_NIGHT, new Facts()));
        consulate.executeHearing();
        return consulate;
    }
}
