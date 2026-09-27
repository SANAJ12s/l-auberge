package ca.ulaval.glo4002.inn.application;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.inn.domain.Inn;
import ca.ulaval.glo4002.inn.domain.InnRepository;
import ca.ulaval.glo4002.inn.infrastructure.InnRepositoryInMemory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class InnServiceTest {

    private InnRepository repository;
    private InnService service;
    private Inn inn;
    private final int aNumber = 67;

    @BeforeEach
    void setUp() {
        repository = mock(InnRepositoryInMemory.class);
        inn = mock(Inn.class);
        service = new InnService(repository);
    }

    @Test
    void whenExecuteNight_thenDelegatesToInn() {
        when(repository.findInn()).thenReturn(inn);

        service.executeNight();

        verify(inn).executeNight();
    }

    @Test
    void whenExecuteNight_thenReturnsCurrentNight() {
        when(repository.findInn()).thenReturn(inn);
        when(inn.executeNight()).thenReturn(aNumber);

        int currentNight = service.executeNight();
        assertEquals(aNumber, currentNight);
    }

    @Test
    void whenExecuteNight_thenSavesInn() {
        when(repository.findInn()).thenReturn(inn);

        service.executeNight();

        verify(repository).save(inn);
    }
}
