package ca.ulaval.glo4002.inn.infrastructure;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.inn.domain.Inn;
import ca.ulaval.glo4002.inn.domain.NightNumber;

import static org.mockito.Mockito.mock;

class InnRepositoryInMemoryTest {

    private InnRepositoryInMemory repository;
    private Inn inn;

    @BeforeEach
    void setUp() {
        inn = mock(Inn.class);
        repository = new InnRepositoryInMemory();
    }

    @Test
    void givenInnToSave_whenSave_thenInnIsSaved() {
        Inn innToSave = new Inn();
        repository.save(innToSave);
        Assertions.assertEquals(NightNumber.first(), repository.findInn().getCurrentNight());
    }
}
