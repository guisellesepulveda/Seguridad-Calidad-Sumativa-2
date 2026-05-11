package com.duoc.backend;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = SecuredController.class)
@AutoConfigureMockMvc(addFilters = false)
public class SecuredControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void testGreetings_DefaultName() throws Exception {
        mockMvc.perform(get("/greetings"))
                .andExpect(status().isOk())
                .andExpect(content().string("Hello {World}"));
    }

    @Test
    void testGreetings_WithName() throws Exception {
        mockMvc.perform(get("/greetings").param("name", "Alice"))
                .andExpect(status().isOk())
                .andExpect(content().string("Hello {Alice}"));
    }
}
