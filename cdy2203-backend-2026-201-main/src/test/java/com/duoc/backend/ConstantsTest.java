package com.duoc.backend;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;

class ConstantsTest {

    @Test
    void debeCrearClaveFirmadaDesdeSecretoBase64() {
        assertNotNull(Constants.getSigningKeyB64(Constants.SUPER_SECRET_KEY));
    }

    @Test
    void debeCrearClaveFirmadaDesdeSecretoPlano() {
        assertNotNull(Constants.getSigningKey("12345678901234567890123456789012"));
    }
}