package ca.ulaval.glo4002.inn.application;

import ca.ulaval.glo4002.inn.application.dto.InnStateDto;
import ca.ulaval.glo4002.inn.domain.Inn;
import ca.ulaval.glo4002.inn.domain.InnRepository;
import ca.ulaval.glo4002.inn.domain.NightNumber;
import ca.ulaval.glo4002.inn.infrastructure.InnRepositoryInMemory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class InnServiceTest {
    private InnRepository repository;
    private InnService service;
    private Inn inn;
    private final int A_NUMBER = 67;

    @BeforeEach
    void setUp() {
        repository = mock(InnRepositoryInMemory.class);
        inn = mock(Inn.class);
        service = new InnService(repository);
        when(repository.findInn()).thenReturn(inn);
        when(inn.executeNight()).thenReturn(new NightNumber(A_NUMBER));
    }

    @Test
    void whenExecuteNight_thenDelegatesToInn() {
        service.executeNight();

        verify(inn).executeNight();
    }

    @Test
    void whenExecuteNight_thenReturnsCurrentNight() {
        int currentNight = service.executeNight();

        assertEquals(A_NUMBER, currentNight);
    }

    @Test
    void whenExecuteNight_thenSavesInn() {
        service.executeNight();

        verify(repository).save(inn);
    }

    @Test
    void whenGetInnState_thenReturnsCurrentNight() {
        when(inn.getCurrentNight()).thenReturn(new NightNumber(A_NUMBER));

        InnStateDto innState = service.getInnState();

        assertEquals(A_NUMBER, innState.currentNight());
    }
}
