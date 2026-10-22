package ca.ulaval.glo4002.consulate.domain;

import ca.ulaval.glo4002.consulate.domain.dimensions.DimensionEntryRules;
import ca.ulaval.glo4002.consulate.domain.files.PassageFiles;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import static org.junit.jupiter.api.Assertions.*;

class ConsulateTest {

    private static final int A_CURRENT_HEARING = 3;
    private static final int A_LAST_READ_NIGHT = 2;


    private Consulate consulate;

    @Mock
    private DimensionEntryRules dimensionEntryRules;

    @BeforeEach
    void setUp() { consulate = new Consulate(dimensionEntryRules);}


}