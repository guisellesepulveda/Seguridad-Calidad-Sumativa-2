package com.duoc.backend;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LoginRequestTest {

    @Test
    void debeGuardarDatosDelConstructor() {
        LoginRequest request = new LoginRequest("juan", "secreto");

        assertEquals("juan", request.getUsername());
        assertEquals("secreto", request.getPassword());
    }

    @Test
    void debeActualizarValoresConSetters() {
        LoginRequest request = new LoginRequest();

        request.setUsername("maria");
        request.setPassword("clave123");

        assertEquals("maria", request.getUsername());
        assertEquals("clave123", request.getPassword());
    }
}