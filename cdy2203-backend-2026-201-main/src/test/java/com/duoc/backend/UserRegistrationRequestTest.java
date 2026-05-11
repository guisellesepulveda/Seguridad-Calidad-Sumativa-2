package com.duoc.backend;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UserRegistrationRequestTest {

    @Test
    void debeGuardarValoresConSetters() {
        UserRegistrationRequest request = new UserRegistrationRequest();

        request.setUsername("carlos");
        request.setEmail("carlos@mail.com");
        request.setPassword("123456");

        assertEquals("carlos", request.getUsername());
        assertEquals("carlos@mail.com", request.getEmail());
        assertEquals("123456", request.getPassword());
    }
}