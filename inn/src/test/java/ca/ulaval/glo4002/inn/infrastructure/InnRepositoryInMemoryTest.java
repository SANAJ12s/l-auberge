package ca.ulaval.glo4002.inn.infrastructure;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.Inn;

import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
class InnRepositoryInMemoryTest {

    private static final int FIRST_NIGHT = 0;

    private InnRepositoryInMemory repository = new InnRepositoryInMemory();

    @Test
    void whenSave_thenInnIsSaved() {
        Inn innToSave = new Inn();

        repository.save(innToSave);

        assertEquals(FIRST_NIGHT, repository.getInn().getCurrentNight());
    }
}
