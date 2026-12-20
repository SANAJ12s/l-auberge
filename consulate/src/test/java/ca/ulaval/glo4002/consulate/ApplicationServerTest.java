package ca.ulaval.glo4002.consulate;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ApplicationServerTest {

    private static final int DEFAULT_PORT = 9092;

    @Test
    void givenNoConfiguredPort_whenResolvePort_thenUsesTheDefaultPort() {
        assertEquals(DEFAULT_PORT, ApplicationServer.resolvePort(null));
    }

    @Test
    void givenABlankPort_whenResolvePort_thenUsesTheDefaultPort() {
        assertEquals(DEFAULT_PORT, ApplicationServer.resolvePort(" "));
    }

    @Test
    void givenAConfiguredPort_whenResolvePort_thenUsesIt() {
        assertEquals(10000, ApplicationServer.resolvePort("10000"));
    }
}
