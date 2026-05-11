package com.duoc.backend;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UserResponseTest {

    @Test
    void debeExponerValoresDelConstructor() {
        UserResponse response = new UserResponse(7, "ana", "ana@mail.com");

        assertEquals(7, response.getId());
        assertEquals("ana", response.getUsername());
        assertEquals("ana@mail.com", response.getEmail());
    }
}