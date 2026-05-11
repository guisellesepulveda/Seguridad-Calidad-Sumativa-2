package com.duoc.seguridadcalidad;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = AppointmentRestController.class)
@AutoConfigureMockMvc(addFilters = false)
public class AppointmentRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BackendService backendService;

    @MockitoBean
    private JwtCookieService jwtCookieService;

    private ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void testGetAllAppointmentsWithToken() throws Exception {
        String token = "valid-token";
        when(jwtCookieService.extractToken(any(HttpServletRequest.class))).thenReturn(token);

        Map<String, Object> appointment = new HashMap<>();
        appointment.put("id", 1);
        appointment.put("description", "Routine Checkup");
        List<Map<String, Object>> list = Collections.singletonList(appointment);
        
        when(backendService.getAppointments(token)).thenReturn(list);

        mockMvc.perform(get("/api/appointments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].description").value("Routine Checkup"));
    }

    @Test
    void testGetAllAppointmentsWithoutToken() throws Exception {
        when(jwtCookieService.extractToken(any(HttpServletRequest.class))).thenReturn(null);

        mockMvc.perform(get("/api/appointments"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void testCreateAppointmentWithToken() throws Exception {
        String token = "valid-token";
        when(jwtCookieService.extractToken(any(HttpServletRequest.class))).thenReturn(token);

        Map<String, Object> requestPayload = new HashMap<>();
        requestPayload.put("description", "Surgery");

        Map<String, Object> savedAppt = new HashMap<>();
        savedAppt.put("id", 2);
        savedAppt.put("description", "Surgery");

        when(backendService.createAppointment(eq(token), any())).thenReturn(savedAppt);

        mockMvc.perform(post("/api/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestPayload)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.description").value("Surgery"));
    }

    @Test
    void testCreateAppointmentWithoutToken() throws Exception {
        when(jwtCookieService.extractToken(any(HttpServletRequest.class))).thenReturn(null);
        Map<String, Object> requestPayload = new HashMap<>();
        requestPayload.put("description", "Surgery");

        mockMvc.perform(post("/api/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestPayload)))
                .andExpect(status().isUnauthorized());
    }
}