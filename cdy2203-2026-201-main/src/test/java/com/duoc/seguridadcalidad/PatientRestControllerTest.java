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

@WebMvcTest(controllers = PatientRestController.class)
@AutoConfigureMockMvc(addFilters = false)
public class PatientRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BackendService backendService;

    @MockitoBean
    private JwtCookieService jwtCookieService;

    private ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void testGetAllPatientsWithToken() throws Exception {
        String token = "valid-token";
        when(jwtCookieService.extractToken(any(HttpServletRequest.class))).thenReturn(token);

        Map<String, Object> patient = new HashMap<>();
        patient.put("id", 1);
        patient.put("name", "John Doe");
        List<Map<String, Object>> patientList = Collections.singletonList(patient);
        
        when(backendService.getPatients(token)).thenReturn(patientList);

        mockMvc.perform(get("/api/patients"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("John Doe"));
    }

    @Test
    void testGetAllPatientsWithoutToken() throws Exception {
        when(jwtCookieService.extractToken(any(HttpServletRequest.class))).thenReturn(null);

        mockMvc.perform(get("/api/patients"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void testCreatePatientWithToken() throws Exception {
        String token = "valid-token";
        when(jwtCookieService.extractToken(any(HttpServletRequest.class))).thenReturn(token);

        Map<String, Object> requestPayload = new HashMap<>();
        requestPayload.put("name", "Jane Doe");

        Map<String, Object> savedPatient = new HashMap<>();
        savedPatient.put("id", 2);
        savedPatient.put("name", "Jane Doe");

        when(backendService.createPatient(eq(token), any())).thenReturn(savedPatient);

        mockMvc.perform(post("/api/patients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestPayload)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.name").value("Jane Doe"));
    }

    @Test
    void testCreatePatientWithoutToken() throws Exception {
        when(jwtCookieService.extractToken(any(HttpServletRequest.class))).thenReturn(null);
        Map<String, Object> requestPayload = new HashMap<>();
        requestPayload.put("name", "Jane Doe");

        mockMvc.perform(post("/api/patients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestPayload)))
                .andExpect(status().isUnauthorized());
    }
}